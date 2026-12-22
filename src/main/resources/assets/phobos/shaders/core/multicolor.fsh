#version 330
layout(std140) uniform PhobosParams {
    mat4 ModelViewMat;
    mat4 ProjMat;
    vec4 color1;
    vec4 color2;
    float time;
};


in vec4 vertexColor;

out vec4 fragColor;

vec4 wave(vec2 pos, vec4 col1, vec4 col2) {
    return mix(col1, col2, sin((distance(vec2(0), pos) - time * 60.0) / 60.0) * 0.5 + 0.5);
}

vec4 getColor() {
    return wave(gl_FragCoord.xy, color1, color2);
}

void main() {
    fragColor = vertexColor * getColor();
}