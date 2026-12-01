#!/data/data/com.termux/files/usr/bin/bash
set -Eeuo pipefail

# AeroWind 2.0.1: sync complete redesign ke repo yang benar, pantau Actions, unduh APK.
REPO="AvoluProject/AeroPill"
REMOTE="https://github.com/${REPO}.git"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
WORK_DIR="$HOME/.cache/aerowind-v2-deploy"
REPO_DIR="$WORK_DIR/repo"

info() { printf '\n\033[1;36m[AeroWind]\033[0m %s\n' "$*"; }
warn() { printf '\n\033[1;33m[Info]\033[0m %s\n' "$*"; }
fail() { printf '\n\033[1;31m[Gagal]\033[0m %s\n' "$*" >&2; exit 1; }

command -v pkg >/dev/null 2>&1 || fail "Jalankan skrip ini dari Termux Android."

if ! command -v git >/dev/null 2>&1; then
  info "Memasang Git..."
  pkg install git -y
fi
if ! command -v gh >/dev/null 2>&1; then
  info "Memasang GitHub CLI untuk memantau build dan mengunduh APK..."
  pkg install gh -y || fail "GitHub CLI gagal dipasang. Coba: pkg install gh -y"
fi
if ! command -v rsync >/dev/null 2>&1; then
  info "Memasang rsync untuk sinkronisasi source yang aman..."
  pkg install rsync -y || fail "rsync gagal dipasang. Coba: pkg install rsync -y"
fi

if ! gh auth status >/dev/null 2>&1; then
  info "Login GitHub diperlukan satu kali."
  gh auth login
fi
gh auth setup-git

# Configure one persistent test-signing key so later APKs can update in place.
SECRET_NAMES="$(gh secret list -R "$REPO" --json name --jq '.[].name' 2>/dev/null || true)"
if ! grep -qx 'AEROWIND_KEYSTORE_BASE64' <<< "$SECRET_NAMES" || ! grep -qx 'AEROWIND_STORE_PASSWORD' <<< "$SECRET_NAMES"; then
  info "Menyiapkan kunci tanda tangan pengembangan yang tetap..."
  if ! command -v keytool >/dev/null 2>&1; then
    info "Memasang OpenJDK agar keytool tersedia..."
    pkg install openjdk-17 -y
  fi
  command -v keytool >/dev/null 2>&1 || fail "keytool tidak tersedia. Pasang OpenJDK 17 lalu ulangi."

  KEY_DIR="$HOME/.config/aerowind"
  KEYSTORE="$KEY_DIR/aerowind-debug.jks"
  mkdir -p "$KEY_DIR"
  chmod 700 "$KEY_DIR"

  if [ ! -f "$KEYSTORE" ]; then
    read -r -s -p "Buat password kunci pengembangan (minimal 6 karakter): " STORE_PASS
    printf '\n'
    read -r -s -p "Ulangi password: " STORE_PASS_CONFIRM
    printf '\n'
    [ "$STORE_PASS" = "$STORE_PASS_CONFIRM" ] || fail "Password tidak cocok."
    [ ${#STORE_PASS} -ge 6 ] || fail "Password minimal 6 karakter."
    keytool -genkeypair -noprompt -v \
      -keystore "$KEYSTORE" -storetype JKS \
      -storepass "$STORE_PASS" -keypass "$STORE_PASS" \
      -alias aerowind-upload -keyalg RSA -keysize 2048 -validity 10000 \
      -dname "CN=AeroWind Development, OU=Testing, O=AvoluProject, C=ID"
    chmod 600 "$KEYSTORE"
  else
    read -r -s -p "Masukkan password kunci AeroWind yang tersimpan: " STORE_PASS
    printf '\n'
    keytool -list -keystore "$KEYSTORE" -storepass "$STORE_PASS" -alias aerowind-upload >/dev/null 2>&1 \
      || fail "Password atau kunci lokal tidak cocok."
  fi

  base64 "$KEYSTORE" | tr -d '\n' | gh secret set AEROWIND_KEYSTORE_BASE64 -R "$REPO"
  printf '%s' "$STORE_PASS" | gh secret set AEROWIND_STORE_PASSWORD -R "$REPO"
  unset STORE_PASS STORE_PASS_CONFIRM
  info "Kunci pengembangan tersimpan sebagai GitHub Secrets (bukan di repo publik)."
else
  info "Kunci tanda tangan tetap sudah tersedia di GitHub Secrets."
fi

# Always build from a fresh clone so an existing remote history is preserved.
# Source is copied into that clone; no force-push and no destructive reset of remote history.
mkdir -p "$WORK_DIR"
rm -rf "$REPO_DIR"
info "Mengambil repository tujuan: ${REPO}..."
git clone "$REMOTE" "$REPO_DIR" || fail "Tidak bisa meng-clone ${REPO}. Periksa akses repo dan login GitHub."
if git -C "$REPO_DIR" show-ref --verify --quiet refs/remotes/origin/main; then
  git -C "$REPO_DIR" checkout -B main origin/main
else
  git -C "$REPO_DIR" checkout -B main
fi

info "Menyinkronkan source AeroWind 2.0.1 ke clone..."
rsync -a --delete --exclude='.git/' "$ROOT/" "$REPO_DIR/"
cd "$REPO_DIR"
git config user.name "AeroWind Builder"
git config user.email "aerowind@users.noreply.github.com"
git add -A
if git diff --cached --quiet; then
  warn "Source sudah identik dengan branch main. Tidak ada commit/build baru yang perlu dibuat."
  exit 0
fi
git commit -m "AeroWind 2.0.1: Indonesian floating workspace with free drag and resize"

COMMIT="$(git rev-parse HEAD)"
info "Mengirim source ke ${REPO}..."
git push --set-upstream origin main

info "Menunggu workflow Android CI..."
RUN_ID=""
for _ in $(seq 1 60); do
  RUN_ID="$(gh run list -R "$REPO" --commit "$COMMIT" --workflow android.yml --json databaseId --jq '.[0].databaseId // empty' 2>/dev/null || true)"
  [ -n "$RUN_ID" ] && break
  sleep 5
done

if [ -z "$RUN_ID" ]; then
  warn "Commit sudah terkirim, tetapi run Actions belum terdeteksi. Buka tab Actions di repo."
  exit 0
fi

info "Memantau build run #${RUN_ID}..."
gh run watch "$RUN_ID" -R "$REPO" --exit-status

OUT="/storage/emulated/0/Download/AeroWind-2.0.1-APKs"
if ! mkdir -p "$OUT" 2>/dev/null; then
  OUT="$HOME/AeroWind-2.0.1-APKs"
  mkdir -p "$OUT"
  warn "Penyimpanan bersama tidak tersedia; APK disimpan di ${OUT}."
fi

gh run download "$RUN_ID" -R "$REPO" --dir "$OUT"
info "Selesai. File APK dan checksum ada di: ${OUT}"
find "$OUT" -type f \( -name '*.apk' -o -name 'SHA256SUMS.txt' \) -print
