#version 410

uniform sampler2D Sampler0;
in vec2 texCoord0;

uniform float STime;
in vec4 vertexColor;

uniform vec4 ColorModulator;
out vec4 fragColor;
float random (in vec2 st) {
    return fract(sin(dot(st.xy,
    vec2(12.9898,78.233)))
    * 43758.5453123);
}
void main() {
    vec2 distort = vec2(0,0);
    if (random(round(STime*5+texCoord0*10)) > 0.95) {
        distort = vec2((random(round(STime+texCoord0*0.005))-0.5)*12);
    }
    vec4 color = texture(Sampler0, texCoord0+distort);
    if (color.a < 0.1) {
        discard;
    }
    if (mod(texCoord0.y+((STime*20)*0.000025),0.005) <= 0.0025) {
        fragColor = vec4(color.r,color.g,color.b, color.a*0.5);
    } else {
        fragColor = vec4(color.r,color.g,color.b, color.a);
    }
    float noise = random(texCoord0+STime);
    noise *= 0.1;
    fragColor += vec4(noise,noise,noise,0);
    fragColor *= ColorModulator;
    fragColor *= vertexColor;
}

