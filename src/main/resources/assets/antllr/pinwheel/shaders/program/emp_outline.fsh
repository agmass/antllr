
uniform sampler2D outlineTexture;

uniform float VeilRenderTime;

float quadraticOut(float t) {
    return -t * (t - 2.0);
}

out vec4 fragColor;
in vec2 texCoord0;
in vec4 vertexColor;
in vec4 worldSpaceCoords;
uniform float TIME		=0.0;
uniform vec3 ourple = vec3(76,0,219);
float exponentialOut(float t) {
    return t == 1.0 ? t : 1.0 - pow(2.0, -10.0 * t);
}

void main() {
    vec2 textureCoords = worldSpaceCoords.xz;
   	textureCoords.y += (VeilRenderTime)*5.0;
    vec2 textureCoords2 = worldSpaceCoords.xz;
   	textureCoords2.y += (VeilRenderTime-4.0)*3.0;
    vec4 originalColor = texture(outlineTexture,textureCoords/6.0);
    vec4 originalColor2 = texture(outlineTexture,textureCoords2/6.0);
    originalColor = vec4(originalColor.rgb * (ourple), originalColor.a);
    originalColor2 = vec4(originalColor2.rgb * (ourple), originalColor2.a);
    
    originalColor += (originalColor2/2.0);
    if (originalColor.a < 0.1) discard;
    fragColor = originalColor;
}




