#version 150

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 SkyPose;

in vec3 Position;

out vec3 vDir;

void main() {
    gl_Position = ProjMat * ModelViewMat * SkyPose * vec4(Position, 1.0);
    vDir = Position;
}
