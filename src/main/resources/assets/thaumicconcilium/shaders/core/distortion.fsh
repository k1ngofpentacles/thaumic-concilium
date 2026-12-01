#version 150

// Port of Thaumic Concilium 1.1.1 distortion.frag (WTFPL/CC0) to a 1.21.1 core shader.
uniform sampler2D Sampler0;
uniform float Time;

in vec2 texCoord0;

out vec4 fragColor;

const float distortionFactor = 0.5;
const float riseFactor = 0.2;

void main() {
    vec4 color = vec4(0.9, 0.9, 0.9, 0.9);
    vec2 mapCoord = texCoord0;
    mapCoord.t -= Time * riseFactor / 10.0;
    vec4 mapValue = texture(Sampler0, mapCoord);
    vec2 offset = (mapValue.xy - vec2(0.5)) * 2.0 * distortionFactor;
    offset *= (1.0 - texCoord0.t);
    fragColor = color * texture(Sampler0, texCoord0 + offset);
}
