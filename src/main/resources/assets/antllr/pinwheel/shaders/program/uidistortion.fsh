
uniform sampler2D DiffuseSampler0;


float quadraticOut(float t) {
    return -t * (t - 2.0);
}

out vec4 fragColor;
in vec2 texCoord;
uniform float TIME		=0.0;
uniform float healthRemaining		=0.0;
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
    float posterLevel = (healthRemaining)*256;

    float ourpleFlash = abs(1.0-exponentialOut(healthRemaining))/2.0;
    ourpleFlash = ourpleFlash * 0.005;
    ourpleFlash *= random((round(((texCoord))*10))*TIME);

    float posterizedRed = round(texture(DiffuseSampler0, texCoord).r*posterLevel)/posterLevel;
    float buggyRed = posterizedRed * (ourple.r*ourpleFlash);

    float posterizedGreen = round(texture(DiffuseSampler0, texCoord).g*posterLevel)/posterLevel;
    float buggyGreen = posterizedGreen * (ourple.g*ourpleFlash);

    float posterizedBlue = round(texture(DiffuseSampler0, texCoord).b*posterLevel)/posterLevel;
    float buggyBlue = posterizedBlue * (ourple.b*ourpleFlash);

    vec3 buggyResult = vec3(posterizedRed+buggyRed,posterizedGreen+buggyGreen,posterizedBlue+buggyBlue);
    vec3 posterizedResult = vec3(posterizedRed,posterizedGreen,posterizedBlue);

    vec3 result = mix(buggyResult, posterizedResult, abs(texCoord.x*2));


    fragColor = vec4(result.r,result.g,result.b,1.0);
}
