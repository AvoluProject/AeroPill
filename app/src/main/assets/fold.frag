#extension GL_OES_EGL_image_external : require
precision highp float;
uniform samplerExternalOES uScreen; uniform mat4 uTextureMatrix; uniform vec2 uScale; uniform vec2 uOffset; varying vec2 vUv;
void main(){
 vec2 source=(vUv-uOffset)/uScale;
 if(source.x<0.0||source.x>1.0||source.y<0.0||source.y>1.0){gl_FragColor=vec4(0.0,0.0,0.0,1.0);return;}
 vec2 st=(uTextureMatrix*vec4(source.x,1.0-source.y,0.0,1.0)).xy;
 gl_FragColor=vec4(texture2D(uScreen,st).rgb,1.0);
}
