uniform sampler2D DiffuseSampler0;
uniform float transitionProgress;

in vec2 texCoord;
out vec4 fragColor;

float snap(float color, float levels) {
    return round(color * levels) / (levels - 1.0);
}

vec3 rgb2hsv(vec3 rgb) {
    float maxValue = max(rgb.r, max(rgb.g, rgb.b));
    float minValue = min(rgb.r, min(rgb.g, rgb.b));
    float delta = maxValue - minValue;
    float saturation = 0;
    if (maxValue > 0) {
        saturation = delta / maxValue;
    }
    float hue = 0.0;
    if (delta == 0.0) {
        hue = 0.0;
    } else if (maxValue == rgb.r) {
        hue = 60 * (rgb.g - rgb.b) / delta;
        if (hue < 0) {
            hue += 360;
        }
    } else if (maxValue == rgb.g) {
        hue = 120;
        hue += 60 * ((rgb.b - rgb.r) / delta);
    } else if (maxValue == rgb.b) {
        hue = 240;
        hue += 60 * ((rgb.r - rgb.g) / delta);
    }
    return vec3(hue / 360.0, saturation, maxValue);
}

vec3 hsv2rgb(vec3 hsv) {
    float chroma = hsv.b * hsv.g;
    float minValue = hsv.b - chroma;
    float x = chroma * (1.0 - abs(mod(hsv.r * 6.0, 2.0) - 1.0));
    float wedge = floor(hsv.r * 6);
    vec3 rgb = vec3(255, 0, 255);
    if (wedge == 0.0) {
        rgb = vec3(chroma, x, 0.0);
    } else if (wedge == 1.0) {
        rgb = vec3(x, chroma, 0.0);
    } else if (wedge == 2.0) {
        rgb = vec3(0.0, chroma, x);
    } else if (wedge == 3.0) {
        rgb = vec3(0, x, chroma);
    } else if (wedge == 4.0) {
        rgb = vec3(x, 0.0, chroma);
    } else if (wedge >= 5.0) {
        rgb = vec3(chroma, 0.0, x);
    }
    rgb.r += minValue;
    rgb.g += minValue;
    rgb.b += minValue;
    return rgb;
}

void main() {
    vec4 previousColor = texture(DiffuseSampler0, texCoord);

    float r = previousColor.r;
    float g = previousColor.g;
    float b = previousColor.b;

    float average = (r + g + b) / 3.0;

    float ar = mix(r, average, 0.5);
    float ag = mix(g, average, 0.8);
    float ab = mix(b, average, 0.2);

    vec3 hsv = rgb2hsv(vec3(ar, ag, ab));

    float snapH = snap(hsv.r, 16);
    float snapS = snap(hsv.g, 16);
    float snapV = snap(hsv.b, 16);

    vec3 finalRGB = hsv2rgb(vec3(hsv.r, hsv.g, snapV));

    fragColor = vec4(finalRGB.r, finalRGB.g, finalRGB.b, previousColor.a);
    fragColor = mix(previousColor, fragColor, transitionProgress);
}