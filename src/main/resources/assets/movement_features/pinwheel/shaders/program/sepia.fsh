uniform sampler2D DiffuseSampler0;
uniform float transitionProgress;

in vec2 texCoord;
out vec4 fragColor;

void main() {
    vec4 previousColor = texture(DiffuseSampler0, texCoord);

    float r = previousColor.r;
    float g = previousColor.g;
    float b = previousColor.b;

    float average = (r + g + b) / 3;

    float ar = mix(r, average, 0.7);
    float ag = mix(g, average, 0.7);
    float ab = mix(b, average, 0.2);

    fragColor = vec4(ar, ag, ab, previousColor.a);
    fragColor = mix(previousColor, fragColor, transitionProgress);
}