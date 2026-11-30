import React, { useEffect, useRef, useState } from 'react';

/**
 * WebGL2 ATC (Atmospheric Topological Curvature) Shader Canvas
 * 
 * Renders a full-screen, high-performance fluid shader background in rich obsidian burgundy
 * and warm brass accents using requestAnimationFrame and u_time.
 * 
 * Provides an automatic graceful fallback to a CSS mesh gradient if WebGL2 is not supported.
 */
export default function AtcShaderCanvas() {
  const canvasRef = useRef(null);
  const [webglSupported, setWebglSupported] = useState(true);

  useEffect(() => {
    const canvas = canvasRef.current;
    if (!canvas) return;

    // Detect WebGL2 support
    let gl = null;
    try {
      gl = canvas.getContext('webgl2', {
        powerPreference: 'high-performance',
        antialias: false,
        alpha: false,
        depth: false,
        stencil: false,
      });
    } catch (e) {
      gl = null;
    }

    if (!gl) {
      console.warn('WebGL2 is not supported by the browser; falling back to CSS background.');
      setWebglSupported(false);
      return;
    }

    // Vertex Shader: Fullscreen quad
    const vsSource = `#version 300 es
      in vec2 a_position;
      void main() {
        gl_Position = vec4(a_position, 0.0, 1.0);
      }
    `;

    // Fragment Shader: Smooth topological domain warping & organic chromatic currents
    const fsSource = `#version 300 es
      precision highp float;
      out vec4 fragColor;
      uniform vec2 u_resolution;
      uniform float u_time;

      float hash(vec2 p) {
        return fract(sin(dot(p, vec2(127.1, 311.7))) * 43758.5453123);
      }

      float noise(vec2 p) {
        vec2 i = floor(p);
        vec2 f = fract(p);
        vec2 u = f * f * (3.0 - 2.0 * f);
        return mix(mix(hash(i + vec2(0.0, 0.0)), hash(i + vec2(1.0, 0.0)), u.x),
                   mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
      }

      float fbm(vec2 p) {
        float v = 0.0;
        float a = 0.5;
        mat2 rot = mat2(cos(0.52), sin(0.52), -sin(0.52), cos(0.52));
        for (int i = 0; i < 4; ++i) {
          v += a * noise(p);
          p = rot * p * 2.05 + vec2(100.0);
          a *= 0.5;
        }
        return v;
      }

      void main() {
        vec2 uv = (gl_FragCoord.xy - 0.5 * u_resolution.xy) / min(u_resolution.x, u_resolution.y);
        float t = u_time * 0.14;

        // Smooth multi-frequency domain warping
        vec2 q = vec2(
          fbm(uv + vec2(0.0, t * 0.18)),
          fbm(uv + vec2(5.2, 1.3 - t * 0.14))
        );

        vec2 r = vec2(
          fbm(uv + 3.8 * q + vec2(1.7, 9.2) + t * 0.12),
          fbm(uv + 3.8 * q + vec2(8.3, 2.8) - t * 0.10)
        );

        float f = fbm(uv + 3.5 * r);

        // NIYOJANA Editorial Palette: Obsidian Burgundy, Velvet Crimson, & Muted Antique Brass
        vec3 col_bg = vec3(0.05, 0.015, 0.025);     // Deep obsidian wine
        vec3 col_burgundy = vec3(0.35, 0.09, 0.14); // Rich velvet burgundy
        vec3 col_crimson = vec3(0.55, 0.12, 0.22);  // Warm deep crimson
        vec3 col_brass = vec3(0.72, 0.54, 0.32);    // Antique brass highlight

        vec3 color = mix(col_bg, col_burgundy, clamp(f * f * 2.4, 0.0, 1.0));
        color = mix(color, col_crimson, clamp(length(q) * 0.65, 0.0, 1.0));
        color = mix(color, col_brass, clamp(pow(r.x, 3.2) * 1.1, 0.0, 0.75));

        // Soft peripheral vignette
        float vignette = 1.0 - smoothstep(0.45, 1.45, length(uv));
        color *= vignette * 0.96;

        fragColor = vec4(color, 1.0);
      }
    `;

    function compileShader(type, source) {
      const shader = gl.createShader(type);
      gl.shaderSource(shader, source);
      gl.compileShader(shader);
      if (!gl.getShaderParameter(shader, gl.COMPILE_STATUS)) {
        console.error('Shader compilation error:', gl.getShaderInfoLog(shader));
        gl.deleteShader(shader);
        return null;
      }
      return shader;
    }

    const vs = compileShader(gl.VERTEX_SHADER, vsSource);
    const fs = compileShader(gl.FRAGMENT_SHADER, fsSource);
    if (!vs || !fs) {
      setWebglSupported(false);
      return;
    }

    const program = gl.createProgram();
    gl.attachShader(program, vs);
    gl.attachShader(program, fs);
    gl.linkProgram(program);

    if (!gl.getProgramParameter(program, gl.LINK_STATUS)) {
      console.error('Program link error:', gl.getProgramInfoLog(program));
      setWebglSupported(false);
      return;
    }

    // Geometry: Fullscreen quad
    const positionBuffer = gl.createBuffer();
    gl.bindBuffer(gl.ARRAY_BUFFER, positionBuffer);
    const positions = new Float32Array([
      -1, -1,
       1, -1,
      -1,  1,
      -1,  1,
       1, -1,
       1,  1,
    ]);
    gl.bufferData(gl.ARRAY_BUFFER, positions, gl.STATIC_DRAW);

    const positionLocation = gl.getAttribLocation(program, 'a_position');
    const resolutionLocation = gl.getUniformLocation(program, 'u_resolution');
    const timeLocation = gl.getUniformLocation(program, 'u_time');

    const vao = gl.createVertexArray();
    gl.bindVertexArray(vao);
    gl.enableVertexAttribArray(positionLocation);
    gl.vertexAttribPointer(positionLocation, 2, gl.FLOAT, false, 0, 0);

    let animationFrameId;
    let startTime = performance.now();

    function resize() {
      const displayWidth = window.innerWidth;
      const displayHeight = window.innerHeight;
      if (canvas.width !== displayWidth || canvas.height !== displayHeight) {
        canvas.width = displayWidth;
        canvas.height = displayHeight;
        gl.viewport(0, 0, displayWidth, displayHeight);
      }
    }

    function render(currentTime) {
      resize();
      gl.useProgram(program);
      gl.bindVertexArray(vao);

      const elapsedTime = (currentTime - startTime) * 0.001;
      gl.uniform2f(resolutionLocation, canvas.width, canvas.height);
      gl.uniform1f(timeLocation, elapsedTime);

      gl.drawArrays(gl.TRIANGLES, 0, 6);
      animationFrameId = requestAnimationFrame(render);
    }

    window.addEventListener('resize', resize);
    animationFrameId = requestAnimationFrame(render);

    return () => {
      cancelAnimationFrame(animationFrameId);
      window.removeEventListener('resize', resize);
      if (gl) {
        gl.deleteProgram(program);
        gl.deleteShader(vs);
        gl.deleteShader(fs);
        gl.deleteBuffer(positionBuffer);
        gl.deleteVertexArray(vao);
      }
    };
  }, []);

  if (!webglSupported) {
    // Graceful CSS Fallback
    return (
      <div
        style={{
          position: 'fixed',
          top: 0,
          left: 0,
          width: '100vw',
          height: '100vh',
          zIndex: 0,
          background: 'radial-gradient(ellipse at 70% 30%, #581825 0%, #3B0E18 45%, #15050A 100%)',
          overflow: 'hidden',
        }}
      >
        <div
          style={{
            position: 'absolute',
            top: '-20%',
            left: '-10%',
            width: '60%',
            height: '60%',
            background: 'radial-gradient(circle, rgba(197, 168, 128, 0.15) 0%, transparent 70%)',
            filter: 'blur(60px)',
          }}
        />
      </div>
    );
  }

  return (
    <canvas
      ref={canvasRef}
      style={{
        position: 'fixed',
        top: 0,
        left: 0,
        width: '100vw',
        height: '100vh',
        zIndex: 0,
        pointerEvents: 'none',
      }}
    />
  );
}