#version 330

layout(std140) uniform PhobosParams {
    mat4 ModelViewMat;
    mat4 ProjMat;
    vec4 ColorModulator;
    float LineWidth;
    vec2 ScreenSize;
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
in vec4 Color;
in vec3 Normal;

out vec2 texCoord;
out vec4 vertexColor;
out float vertexDistance;

void main() {
    vec3 viewPos = (ModelViewMat * vec4(Position, 1.0)).xyz;
    vec4 pos = ProjMat * vec4(viewPos, 1.0);
    pos.xy += (Normal.xy * LineWidth) * pos.w / 256.0;
    gl_Position = pos;
    texCoord = Position.xy;
    vertexColor = Color;
    vertexDistance = length(Position);
}