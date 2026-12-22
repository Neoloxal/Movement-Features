uniform sampler2D DiffuseSampler0;
uniform float speedProgress;

in vec2 texCoord;
out vec4 fragColor;

uniform float pi = 3.14;

uniform int points = 24;
uniform float outerRadius = 0.8;
uniform float innerRadius = 0.2;

uniform float GameTime;

float snap(float color, float levels) {
    return round(color * levels) / (levels - 1.0);
}

float lerp(float start, float end, float delta) {
    return ((end - start) * delta) + start;
}

void main() {
    vec4 previousColor = texture(DiffuseSampler0, texCoord);

    if (speedProgress <= 0.0) {
        fragColor = previousColor;
        return;
    }

    vec2 centered = texCoord - 0.5;
    float centerDistance = length(centered);

    vec2 zero = normalize(vec2(0.5, 0.5));
    float angleDeg = degrees(acos(clamp(dot(zero, normalize(centered)), -1.0, 1.0))) + 180;

    float seconds = GameTime * 1200.0;
    angleDeg += sin(seconds * 2) * 5;

    float anglePerPoint = 360.0 / float(points);
    float angleDist = abs((anglePerPoint - mod(angleDeg, anglePerPoint)) - (anglePerPoint / 2)) / (anglePerPoint / 2);


    float maxMagnitude = lerp(lerp(0.7, innerRadius, speedProgress) + sin(seconds / 2) * 0.08, outerRadius + sin(seconds / 2) * 0.03, angleDist);
    bool inStar = bool(centerDistance <= maxMagnitude);

    if (!inStar) {
        fragColor = vec4(1, 1, 1, 1);
    } else {
        // fragColor = vec4(angleDist, angleDist, angleDist, 1);
        fragColor = previousColor;
    }
}