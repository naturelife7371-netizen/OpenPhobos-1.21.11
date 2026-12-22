#version 330

layout(std140) uniform PhobosParams {
    mat4 ModelViewMat;
    mat4 ProjMat;
    vec4 ColorModulator;
    float FogStart;
    float FogEnd;
    vec4 FogColor;
    int FogShape;
    vec2 resolution;
    float time;
    vec3 lead;
    vec3 trail;
    int mode;
};

in vec3 Position;

out vec2 texCoord;
out vec4 vertexColor;
out float vertexDistance;

void main() {
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    texCoord = Position.xy;
    vertexColor = vec4(1.0);
    vertexDistance = length(Position);
}