#!/usr/bin/env node
'use strict';
const fs = require('fs');
const vm = require('vm');
const path = require('path');
const root = path.resolve(__dirname, '..');
const source = fs.readFileSync(path.join(root, 'app/src/main/assets/aerowind/calculator.js'), 'utf8');
const context = { window: {} };
vm.runInNewContext(source, context, { timeout: 1000 });
const evaluate = context.window.AeroCalculator.evaluate;
const cases = [
  ['2+3*4', 14],
  ['(2+3)^2', 25],
  ['sqrt(81)', 9],
  ['sin(30)', 0.5],
  ['cos(60)', 0.5],
  ['log(100)', 2],
  ['ln(1)', 0],
  ['50%', 0.5],
  ['abs(-8)', 8],
  ['pi*2', Math.PI * 2]
];
for (const [expression, expected] of cases) {
  const actual = evaluate(expression);
  if (!Number.isFinite(actual) || Math.abs(actual - expected) > 1e-9) {
    throw new Error(`${expression}: expected ${expected}, received ${actual}`);
  }
  process.stdout.write(`PASS ${expression}\n`);
}
for (const expression of ['2+', 'sqrt(-1)', 'window.alert(1)', '1/0']) {
  let rejected = false;
  try { evaluate(expression); } catch { rejected = true; }
  if (!rejected) throw new Error(`Unsafe or invalid expression was accepted: ${expression}`);
  process.stdout.write(`PASS rejects ${expression}\n`);
}
