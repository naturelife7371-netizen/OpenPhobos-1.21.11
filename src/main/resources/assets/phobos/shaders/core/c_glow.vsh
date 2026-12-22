#version 330

layout(std140) uniform PhobosParams {
    mat4 ModelViewMat;
    mat4 ProjMat;
    vec2 InputResolution;
    vec4 color1;
    float radius;
    vec2 coord;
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