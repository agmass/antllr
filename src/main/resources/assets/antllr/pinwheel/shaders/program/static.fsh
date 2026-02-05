
uniform sampler2D DiffuseSampler0;


out vec4 fragColor;
in vec2 texCoord;
uniform float Opacity		=1.0;
uniform float TIME		=0.0;

float random (in vec2 st) {
    return fract(sin(dot(st.xy,
    vec2(12.9898,78.233)))
    * 43758.5453123);
}


void main() {

    fragColor = texture(DiffuseSampler0, texCoord);
    float color = random(vec2(round(texCoord.x*40.0)+TIME,(round(texCoord.y*40.0)+TIME)));

    fragColor.r = mix(fragColor.r, color, Opacity);
    fragColor.g = mix(fragColor.g, color, Opacity);
    fragColor.b = mix(fragColor.b, color, Opacity);
}
