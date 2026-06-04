
uniform sampler2D DiffuseSampler0;


float quadraticOut(float t) {
    return -t * (t - 2.0);
}

out vec4 fragColor;
in vec2 texCoord;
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

    vec2 distort = vec2(0,0);
    if (random(round(vec2(0,TIME)*5+texCoord*10)) > 0.95) {
        distort = vec2((random(round(TIME+texCoord*0.005))-0.5)*12);
    }
    float y = round(texCoord.y*300.0)/300.0;
    vec4 originalColor = texture(DiffuseSampler0, texCoord);
    float shift = (mod(sin(random(vec2(0,y+TIME))),0)-0.5)*(0.025*abs(sin(TIME)));
    shift *= 0.5;
    vec2 coord = texCoord+vec2(shift,0);
    vec4 color = texture(DiffuseSampler0, mod(coord+distort,1.0));

    float change = abs(originalColor.r - color.r) + abs(originalColor.g - color.g) + abs(originalColor.b - color.b);
    float distanceToCenter = (distance(texCoord.x, 0.5)+distance(texCoord.x, 0.5));

    color = mix(color, vec4(ourple.r,ourple.g,ourple.b,255)/255.0, change*distanceToCenter);
    fragColor = color;
}
