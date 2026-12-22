#version 330

layout(std140) uniform PhobosParams {
    mat4 ModelViewMat;
    mat4 ProjMat;
    vec4 ColorModulator;
    vec4 color1;
    vec4 color2;
    vec2 resolution;
    float time;
};

in vec3 Position;
in vec4 Color;

out vec2 texCoord;
out vec4 vertexColor;
out float vertexDistance;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = Position.xy;
    vertexColor = Color;
    vertexDistance = length(Position);
}