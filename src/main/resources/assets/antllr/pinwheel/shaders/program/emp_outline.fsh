
uniform sampler2D outlineTexture;


float quadraticOut(float t) {
    return -t * (t - 2.0);
}

out vec4 fragColor;
in vec2 texCoord0;
uniform float TIME		=0.0;
uniform vec3 ourple = vec3(76,0,219);
float exponentialOut(float t) {
    return t == 1.0 ? t : 1.0 - pow(2.0, -10.0 * t);
}
float random (in vec2 st) {
    return fract(sin(dot(st.xy,
    vec2(12.9898,78.233)))
    * 43758.5453123);
}


void main() {

    vec4 originalColor = texture(outlineTexture, texCoord0);
    //(random(round(texCoord0*400)/400)-0.5f)
    float randomness = random(vec2(TIME,TIME)+(round(texCoord0*300)/300));
    originalColor.a = clamp(originalColor.a+randomness,0,1);
    fragColor = originalColor;
}
