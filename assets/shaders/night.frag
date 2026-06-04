#ifdef GL_ES
    precision mediump float;
#endif

varying vec4 v_color;
varying vec2 v_texCoords;

uniform sampler2D u_texture;
uniform vec3 u_ambient;

void main() {
    vec4 tex   = texture2D(u_texture, v_texCoords);
    gl_FragColor = vec4(tex.rgb * v_color.rgb * u_ambient, tex.a * v_color.a);
}
