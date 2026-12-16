/* حسنة — عالم الطريق ثلاثي الأبعاد. كل الحساب محلي، ولا أي طلب شبكة. */
(function () {
  'use strict';
  var THREE = window.THREE;
  var UP = new THREE.Vector3(0, 1, 0);

  /* ---------------- seeded random + noise ---------------- */
  function mulberry(a) {
    return function () {
      a |= 0; a = a + 0x6D2B79F5 | 0;
      var t = Math.imul(a ^ a >>> 15, 1 | a);
      t = t + Math.imul(t ^ t >>> 7, 61 | t) ^ t;
      return ((t ^ t >>> 14) >>> 0) / 4294967296;
    };
  }
  function hashIdx(i) { var h = (i * 2654435761) % 4294967296; return h < 0 ? h + 4294967296 : h; }

  function noiseMaker(seed) {
    var rnd = mulberry(seed), p = [], i;
    for (i = 0; i < 256; i++) p.push(rnd());
    function at(x, y) {
      var xi = Math.floor(x), yi = Math.floor(y), xf = x - xi, yf = y - yi;
      function h(a, b) { return p[((a * 73 + b * 151) & 255 + 256) & 255]; }
      var v00 = h(xi, yi), v10 = h(xi + 1, yi), v01 = h(xi, yi + 1), v11 = h(xi + 1, yi + 1);
      var u = xf * xf * (3 - 2 * xf), v = yf * yf * (3 - 2 * yf);
      return (v00 * (1 - u) + v10 * u) * (1 - v) + (v01 * (1 - u) + v11 * u) * v;
    }
    return function (x, y) {
      var s = 0, amp = 0.55, f = 1;
      for (var k = 0; k < 4; k++) { s += at(x * f, y * f) * amp; amp *= 0.5; f *= 2.1; }
      return s;
    };
  }

  /* ---------------- the 100 worlds, from parameters ---------------- */
  var SKIES = [
    { top: 0x2f8f8b, hor: 0xf7ecd0, fog: 0xeee2c3, hemiS: 0xdff3ee, hemiG: 0xcbb894, ground: 0xc9a86f,
      ntop: 0x04161d, nhor: 0x16474e, nfog: 0x0d2a33, nground: 0x6b5a3d },
    { top: 0x3a7fa8, hor: 0xf6e4c4, fog: 0xe9dcc0, hemiS: 0xdceff5, hemiG: 0xc6b493, ground: 0xb98d63,
      ntop: 0x08182b, nhor: 0x1d3f52, nfog: 0x102331, nground: 0x60503a },
    { top: 0x1f7f74, hor: 0xf3efd6, fog: 0xe6e7cd, hemiS: 0xe2f5ec, hemiG: 0xc9c39c, ground: 0xa8a068,
      ntop: 0x061c1e, nhor: 0x14484a, nfog: 0x0c2a2b, nground: 0x585437 },
    { top: 0x4b8f9c, hor: 0xfbeed2, fog: 0xf0e5c8, hemiS: 0xe8f6f3, hemiG: 0xd3c3a0, ground: 0xc99a86,
      ntop: 0x0a1e26, nhor: 0x1b4c58, nfog: 0x102b33, nground: 0x64503f },
    { top: 0x2a8a7a, hor: 0xfae6c8, fog: 0xefe0c2, hemiS: 0xe0f4ea, hemiG: 0xccb897, ground: 0xa9b585,
      ntop: 0x05191c, nhor: 0x134246, nfog: 0x0b272a, nground: 0x54603f },
    { top: 0x5b8fa0, hor: 0xfdf3dd, fog: 0xf2e9d4, hemiS: 0xeaf7f8, hemiG: 0xd8cbae, ground: 0xb3a793,
      ntop: 0x0b1b25, nhor: 0x1d4655, nfog: 0x112a34, nground: 0x585046 },
    { top: 0x227b86, hor: 0xf1ead0, fog: 0xe5dfc4, hemiS: 0xdff2f2, hemiG: 0xc7bd9a, ground: 0xc8a45a,
      ntop: 0x071a20, nhor: 0x144048, nfog: 0x0c262c, nground: 0x6a5530 },
    { top: 0x3d8a86, hor: 0xf8e8cd, fog: 0xeddfc6, hemiS: 0xe3f4f0, hemiG: 0xcfbf9d, ground: 0xd2bb8a,
      ntop: 0x091b1f, nhor: 0x1a454b, nfog: 0x0f282d, nground: 0x71633f }
  ];
  var TERRAINS = ['dunes', 'terraces', 'islands', 'ridge', 'plains', 'canyon'];
  var LANDMARKS = ['gate', 'beacon', 'tree', 'pillars', 'ring', 'city'];
  var ROBES = [0x1f6f6b, 0x245f7a, 0x2a6b5c, 0x275f6b, 0x1d6a6a, 0x2f5f74];

  function worldParams(i) {
    i = ((i % 100) + 100) % 100;
    var r = mulberry(1000 + hashIdx(i + 7) % 100000);
    var sky = SKIES[Math.floor(r() * SKIES.length)];
    var terrain = TERRAINS[Math.floor(r() * TERRAINS.length)];
    var landmark = LANDMARKS[Math.floor(r() * LANDMARKS.length)];
    return {
      index: i, seed: Math.floor(r() * 1e6),
      sky: sky, terrain: terrain, landmark: landmark,
      robe: ROBES[Math.floor(r() * ROBES.length)],
      wind: 0.5 + r() * 1.4,
      curve: 0.6 + r() * 1.9,
      rise: 3.5 + r() * 7.0,
      hills: 2.0 + r() * 7.0,
      haze: 0.85 + r() * 0.5,
      clouds: 9 + Math.floor(r() * 10),
      nearClouds: 3 + Math.floor(r() * 4),
      lanterns: 8 + Math.floor(r() * 10),
      landmarkAt: 0.56 + r() * 0.18,
      landmarkSize: 0.75 + r() * 0.55,
      gold: r() > 0.5 ? 0xb8912f : 0xc9a24a,
      stars: 0.4 + r() * 0.6
    };
  }
  function worldIndexFor(stage, dayNumber) {
    return ((stage - 1) * 13 + (dayNumber | 0) * 7) % 100;
  }

  /* ---------------- textures generated in memory ---------------- */
  function tex(w, h, draw) {
    var c = document.createElement('canvas'); c.width = w; c.height = h;
    draw(c.getContext('2d'), w, h);
    var t = new THREE.CanvasTexture(c); t.encoding = THREE.sRGBEncoding; return t;
  }
  function cloudTex() {
    return tex(256, 256, function (g, w, h) {
      var b = [[128, 150, 84], [88, 160, 62], [172, 158, 58], [118, 118, 58], [70, 132, 40], [188, 130, 42], [150, 100, 34]];
      for (var i = 0; i < b.length; i++) {
        var rg = g.createRadialGradient(b[i][0], b[i][1], 0, b[i][0], b[i][1], b[i][2]);
        rg.addColorStop(0, 'rgba(255,255,255,0.95)'); rg.addColorStop(0.55, 'rgba(255,255,255,0.5)');
        rg.addColorStop(1, 'rgba(255,255,255,0)');
        g.fillStyle = rg; g.beginPath(); g.arc(b[i][0], b[i][1], b[i][2], 0, 6.2832); g.fill();
      }
      var lg = g.createLinearGradient(0, h * 0.58, 0, h);
      lg.addColorStop(0, 'rgba(0,0,0,0)'); lg.addColorStop(1, 'rgba(0,0,0,0.6)');
      g.globalCompositeOperation = 'destination-out'; g.fillStyle = lg; g.fillRect(0, h * 0.58, w, h * 0.42);
      g.globalCompositeOperation = 'source-over';
    });
  }
  function glowTex() {
    return tex(128, 128, function (g, w, h) {
      var rg = g.createRadialGradient(64, 64, 0, 64, 64, 64);
      rg.addColorStop(0, 'rgba(255,255,255,1)'); rg.addColorStop(0.25, 'rgba(255,255,255,0.5)');
      rg.addColorStop(1, 'rgba(255,255,255,0)');
      g.fillStyle = rg; g.fillRect(0, 0, w, h);
    });
  }
  function stoneTex() {
    return tex(256, 256, function (g, w, h) {
      g.fillStyle = '#e6d9bd'; g.fillRect(0, 0, w, h);
      for (var i = 0; i < 1400; i++) {
        g.fillStyle = 'rgba(110,92,64,' + (Math.random() * 0.07) + ')';
        g.fillRect(Math.random() * w, Math.random() * h, 2 + Math.random() * 6, 1 + Math.random() * 3);
      }
      g.strokeStyle = 'rgba(120,102,74,0.16)'; g.lineWidth = 1.5;
      for (var y = 0; y <= h; y += 64) { g.beginPath(); g.moveTo(0, y + 0.5); g.lineTo(w, y + 0.5); g.stroke(); }
      g.strokeStyle = 'rgba(255,255,255,0.12)'; g.lineWidth = 1;
      for (var y2 = 2; y2 <= h; y2 += 64) { g.beginPath(); g.moveTo(0, y2 + 0.5); g.lineTo(w, y2 + 0.5); g.stroke(); }
    });
  }
  function blobTex() {
    return tex(128, 128, function (g, w, h) {
      var rg = g.createRadialGradient(64, 64, 0, 64, 64, 62);
      rg.addColorStop(0, 'rgba(0,0,0,0.5)'); rg.addColorStop(0.5, 'rgba(0,0,0,0.2)');
      rg.addColorStop(1, 'rgba(0,0,0,0)');
      g.fillStyle = rg; g.fillRect(0, 0, w, h);
    });
  }

  /* ---------------- state ---------------- */
  var W = { t: 0.06, target: 0.06, walk: 0, vel: 0, night: false, ready: false,
            frames: 0, slow: 0, degraded: false, p: worldParams(0), stage: 1 };
  var renderer, scene, camera, sky, stars, glowSprite, skyHalo, sunLight, hemi, clock,
      curve, groundGroup, pathGroup, cloudGroup, landmarkGroup, lanternGlow = [],
      seaClouds = [], nearClouds = [], charGroup, armL, armR, legL, legR, charPos = new THREE.Vector3(),
      camPos = new THREE.Vector3(), camAim = new THREE.Vector3(), tanV = new THREE.Vector3(),
      lanternGroups = [], landmarkPos = new THREE.Vector3(), charSpriteD, charSpriteN, charSpriteReady = false,
      texCloud, texGlow, texStone, texBlob, matStone, matGold;

  function widthFn(u) { return 0.95 + 0.16 * Math.sin(u * 9.0 + W.p.index) + 0.08 * Math.cos(u * 4.0); }

  function buildCurve(p) {
    var pts = [], i, n = 9, rnd = mulberry(p.seed);
    for (i = 0; i <= n; i++) {
      var u = i / n;
      var x = Math.sin(u * 6.0 + p.index * 0.7) * p.curve + Math.sin(u * 2.2 + p.seed * 0.01) * p.curve * 0.6;
      var y = Math.pow(u, 1.35) * p.rise + Math.sin(u * 5.0 + p.seed) * 0.25;
      var z = 10 - u * 118;
      pts.push(new THREE.Vector3(x + (rnd() - 0.5) * 0.4, y, z));
    }
    curve = new THREE.CatmullRomCurve3(pts, false, 'catmullrom', 0.4);
  }

  /* ---------------- terrain ---------------- */
  function terrainHeight(p, nx, nz, noise) {
    var v = noise(nx, nz);
    if (p.terrain === 'dunes') return v * p.hills * 1.4;
    if (p.terrain === 'terraces') return Math.floor(v * 7) / 7 * p.hills * 1.5;
    if (p.terrain === 'ridge') return Math.pow(1 - Math.abs(v - 0.5) * 2, 2.2) * p.hills * 2.2;
    if (p.terrain === 'canyon') return -Math.pow(Math.abs(v - 0.5) * 2, 1.6) * p.hills * 1.8;
    if (p.terrain === 'plains') return v * p.hills * 0.45;
    return v * p.hills * 0.9;
  }

  var groundNoise = null;
  function groundAt(x, z) {
    var p = W.p;
    if (!groundNoise) return 0;
    var n1 = groundNoise(x * 0.035, z * 0.035), n2 = groundNoise(x * 0.11 + 9, z * 0.11 + 3);
    var h = terrainHeight(p, x * 0.035, z * 0.035, groundNoise) + n2 * 0.9
      + Math.sin(x * 0.012 + p.seed * 0.01) * p.hills * 0.9
      + Math.cos(z * 0.009 - p.seed * 0.02) * p.hills * 0.7;
    if (p.terrain === 'islands') {
      var cell = groundNoise(x * 0.02 + 40, z * 0.02 + 40);
      h = cell > 0.52 ? (cell - 0.52) * p.hills * 6.0 + n2 : -6 - n2 * 2;
    }
    var dip = Math.max(0, 1 - Math.abs(x) / 22);
    return h * (1 - dip * 0.7) - dip * 0.9;
  }

  function buildGround(p) {
    groundGroup = new THREE.Group();
    var noise = noiseMaker(p.seed + 11);
    groundNoise = noise;
    var SEG = 132, SIZE = 230, half = SIZE / 2;
    var pos = [], col = [], idx = [], i, j;
    var gc = new THREE.Color(W.night ? p.sky.nground : p.sky.ground);
    gc.convertSRGBToLinear();
    var cBase = gc.clone(), cDark = gc.clone().multiplyScalar(0.55);
    for (j = 0; j <= SEG; j++) {
      for (i = 0; i <= SEG; i++) {
        var gx = (i / SEG - 0.5) * SIZE, gz = (j / SEG - 0.5) * SIZE - 45;
        var n1 = noise(gx * 0.035, gz * 0.035), n2 = noise(gx * 0.11 + 9, gz * 0.11 + 3);
        var h = terrainHeight(p, gx * 0.035, gz * 0.035, noise) + n2 * 0.9
          + Math.sin(gx * 0.012 + p.seed * 0.01) * p.hills * 0.9
          + Math.cos(gz * 0.009 - p.seed * 0.02) * p.hills * 0.7;
        if (p.terrain === 'islands') {
          var cell = noise(gx * 0.02 + 40, gz * 0.02 + 40);
          h = cell > 0.52 ? (cell - 0.52) * p.hills * 6.0 + n2 : -6 - n2 * 2;
        }
        var distFromPath = Math.abs(gx);
        var dip = Math.max(0, 1 - distFromPath / 22);
        h = h * (1 - dip * 0.7) - dip * 0.9;
        pos.push(gx, h, gz);
        var mixv = Math.max(0, Math.min(1, (n2 - 0.25) * 1.6));
        var cc = cBase.clone().lerp(cDark, mixv * 0.85);
        var sh = Math.max(0.6, Math.min(1.3, 0.72 + n1 * 0.75));
        cc.multiplyScalar(sh);
        col.push(cc.r, cc.g, cc.b);
      }
    }
    for (j = 0; j < SEG; j++) {
      for (i = 0; i < SEG; i++) {
        var a = j * (SEG + 1) + i, b = a + 1, c2 = a + SEG + 1, d = c2 + 1;
        idx.push(a, c2, b, b, c2, d);
      }
    }
    var g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    g.setAttribute('color', new THREE.Float32BufferAttribute(col, 3));
    g.setIndex(idx); g.computeVertexNormals();
    var mesh = new THREE.Mesh(g, new THREE.MeshStandardMaterial({ color: 0xffffff, vertexColors: true, roughness: 1.0, metalness: 0.0 }));
    mesh.frustumCulled = false;
    groundGroup.add(mesh);
    scene.add(groundGroup);
  }

  /* ---------------- the road ---------------- */
  function ribbon(widthF, yOff, mat, vRep) {
    var N = 220, pos = [], uv = [], idx = [], i;
    for (i = 0; i <= N; i++) {
      var u = i / N, p = curve.getPointAt(u), tan = curve.getTangentAt(u).normalize();
      var side = new THREE.Vector3().crossVectors(tan, UP).normalize();
      var w = widthF(u);
      var a = p.clone().addScaledVector(side, w), b = p.clone().addScaledVector(side, -w);
      pos.push(a.x, a.y + yOff, a.z, b.x, b.y + yOff, b.z);
      uv.push(0, u * vRep, 1, u * vRep);
      if (i < N) { var k = i * 2; idx.push(k, k + 1, k + 2, k + 1, k + 3, k + 2); }
    }
    var g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    g.setAttribute('uv', new THREE.Float32BufferAttribute(uv, 2));
    g.setIndex(idx); g.computeVertexNormals();
    var m = new THREE.Mesh(g, mat); m.frustumCulled = false; return m;
  }
  function skirt(mat) {
    var N = 220, pos = [], idx = [], i;
    for (i = 0; i <= N; i++) {
      var u = i / N, p = curve.getPointAt(u), tan = curve.getTangentAt(u).normalize();
      var side = new THREE.Vector3().crossVectors(tan, UP).normalize(), w = widthFn(u);
      var l = p.clone().addScaledVector(side, w), r = p.clone().addScaledVector(side, -w);
      pos.push(l.x, l.y, l.z, l.x, l.y - 1.3, l.z, r.x, r.y, r.z, r.x, r.y - 1.3, r.z);
      if (i < N) {
        var k = i * 4;
        idx.push(k, k + 1, k + 4, k + 1, k + 5, k + 4);
        idx.push(k + 2, k + 6, k + 3, k + 3, k + 6, k + 7);
      }
    }
    var g = new THREE.BufferGeometry();
    g.setAttribute('position', new THREE.Float32BufferAttribute(pos, 3));
    g.setIndex(idx); g.computeVertexNormals();
    var m = new THREE.Mesh(g, mat); m.frustumCulled = false; return m;
  }

  function buildPath(p) {
    pathGroup = new THREE.Group();
    matStone = new THREE.MeshStandardMaterial({ color: 0xf3e7cb, map: texStone, roughness: 0.95, side: THREE.DoubleSide });
    matStone.map.wrapS = matStone.map.wrapT = THREE.RepeatWrapping;
    matGold = new THREE.MeshStandardMaterial({ color: p.gold, roughness: 0.35, metalness: 0.55,
      emissive: new THREE.Color(p.gold), emissiveIntensity: 0.35 });
    pathGroup.add(ribbon(widthFn, 0, matStone, 18));
    pathGroup.add(skirt(new THREE.MeshStandardMaterial({ color: 0xc7b492, roughness: 1.0, side: THREE.DoubleSide })));
    pathGroup.add(ribbon(function (u) { return widthFn(u) - 0.02; }, 0.014, matGold, 1));
    pathGroup.add(ribbon(function (u) { return widthFn(u) - 0.34; }, 0.014, matGold, 1));
    scene.add(pathGroup);
  }

  function buildLanterns(p) {
    var poleMat = new THREE.MeshStandardMaterial({ color: 0x2c4a4a, roughness: 0.7, metalness: 0.3 });
    var glowMat = new THREE.SpriteMaterial({ map: texGlow, color: 0xffc978, transparent: true,
      opacity: 0.4, depthWrite: false, blending: THREE.AdditiveBlending });
    for (var i = 0; i < p.lanterns; i++) {
      var u = 0.09 + 0.9 * (i / Math.max(1, p.lanterns - 1));
      var pt = curve.getPointAt(u), tan = curve.getTangentAt(u).normalize();
      var side = new THREE.Vector3().crossVectors(tan, UP).normalize()
        .multiplyScalar((i % 2 === 0 ? 1 : -1) * (widthFn(u) + 0.4));
      var grp = new THREE.Group();
      var pole = new THREE.Mesh(new THREE.CylinderGeometry(0.045, 0.06, 1.05, 6), poleMat);
      pole.position.y = 0.52; grp.add(pole);
      var lamp = new THREE.Mesh(new THREE.SphereGeometry(0.16, 9, 7),
        new THREE.MeshStandardMaterial({ color: 0xffd98a, emissive: new THREE.Color(0xffc36a),
          emissiveIntensity: 1.0, roughness: 0.4 }));
      lamp.position.y = 1.15; grp.add(lamp);
      var gl = new THREE.Sprite(glowMat.clone());
      gl.scale.set(1.8, 1.8, 1); gl.position.y = 1.15; grp.add(gl);
      grp.position.copy(pt.clone().add(side));
      pathGroup.add(grp); lanternGlow.push(gl); lanternGroups.push(grp);
    }
  }

  function buildClouds(p) {
    var rnd = mulberry(p.seed + 3), i;
    for (i = 0; i < p.clouds; i++) {
      var s = new THREE.Sprite(new THREE.SpriteMaterial({ map: texCloud, color: 0xffffff,
        transparent: true, opacity: 0.22 + rnd() * 0.28, depthWrite: false }));
      var u = rnd(), pt = curve.getPointAt(Math.min(0.999, u));
      s.position.set(pt.x + (rnd() < 0.5 ? -1 : 1) * (26 + rnd() * 46), pt.y - 7 - rnd() * 12, pt.z - 18 + (rnd() - 0.5) * 44);
      var sc = 12 + rnd() * 26; s.scale.set(sc, sc * 0.72, 1);
      s.userData.drift = 0.06 + rnd() * 0.2; s.userData.base = s.position.x;
      cloudGroup.add(s); seaClouds.push(s);
    }
    for (i = 0; i < p.nearClouds; i++) {
      var s2 = new THREE.Sprite(new THREE.SpriteMaterial({ map: texCloud, color: 0xffffff,
        transparent: true, opacity: 0.16 + rnd() * 0.18, depthWrite: false }));
      var u2 = rnd(), p2 = curve.getPointAt(Math.min(0.999, u2));
      s2.position.set(p2.x + (rnd() - 0.5) * 26, p2.y + 0.6 + rnd() * 4.5, p2.z - 10 + (rnd() - 0.5) * 22);
      var sc2 = 4.5 + rnd() * 8; s2.scale.set(sc2, sc2 * 0.68, 1);
      s2.userData.drift = 0.04 + rnd() * 0.12; s2.userData.base = s2.position.x;
      cloudGroup.add(s2); nearClouds.push(s2);
    }
  }

  /* ---------------- landmark (the world's signature) ---------------- */
  function buildLandmark(p) {
    var g = new THREE.Group();
    var stone = new THREE.MeshStandardMaterial({ color: 0xe8dcc0, roughness: 0.85 });
    var gold = new THREE.MeshStandardMaterial({ color: p.gold, roughness: 0.4, metalness: 0.6,
      emissive: new THREE.Color(p.gold), emissiveIntensity: 0.3 });
    var S = p.landmarkSize;
    if (p.landmark === 'gate') {
      var l = new THREE.Mesh(new THREE.BoxGeometry(0.7 * S, 6 * S, 0.7 * S), stone); l.position.set(-3 * S, 3 * S, 0);
      var r = l.clone(); r.position.x = 3 * S;
      var top = new THREE.Mesh(new THREE.TorusGeometry(3.0 * S, 0.35 * S, 8, 20, Math.PI), gold);
      top.position.y = 6 * S; top.rotation.z = Math.PI;
      g.add(l, r, top);
    } else if (p.landmark === 'beacon') {
      var shaft = new THREE.Mesh(new THREE.CylinderGeometry(0.5 * S, 1.2 * S, 11 * S, 10), stone);
      shaft.position.y = 5.5 * S;
      var cap = new THREE.Mesh(new THREE.SphereGeometry(0.75 * S, 12, 10), gold); cap.position.y = 11.4 * S;
      var halo = new THREE.Sprite(new THREE.SpriteMaterial({ map: texGlow, color: 0xffd98a, transparent: true,
        opacity: 0.5, depthWrite: false, blending: THREE.AdditiveBlending }));
      halo.scale.set(6 * S, 6 * S, 1); halo.position.y = 11.4 * S;
      g.add(shaft, cap, halo);
    } else if (p.landmark === 'tree') {
      var trunk = new THREE.Mesh(new THREE.CylinderGeometry(0.20 * S, 0.38 * S, 4.4 * S, 8),
        new THREE.MeshStandardMaterial({ color: 0x6d5a44, roughness: 1 }));
      trunk.position.y = 2.2 * S;
      g.add(trunk);
      var crownMat = new THREE.MeshStandardMaterial({ color: 0x2f7a63, roughness: 0.9 });
      for (var k = 0; k < 5; k++) {
        var cr = new THREE.Mesh(new THREE.SphereGeometry((0.85 + (k % 3) * 0.32) * S, 12, 9), crownMat);
        cr.position.set(Math.cos(k * 2.1) * 0.9 * S, (4.3 + (k % 3) * 0.5) * S, Math.sin(k * 2.1) * 0.9 * S);
        g.add(cr);
      }
    } else if (p.landmark === 'pillars') {
      for (var i = 0; i < 4; i++) {
        var hgt = (7 + (i % 2) * 3) * S;
        var pl = new THREE.Mesh(new THREE.CylinderGeometry(0.45 * S, 0.55 * S, hgt, 9), stone);
        pl.position.set((i - 1.5) * 4.5 * S, hgt / 2, (i % 2) * 2.5 * S);
        g.add(pl);
      }
      var ring = new THREE.Mesh(new THREE.TorusGeometry(2.4 * S, 0.18 * S, 8, 26), gold);
      ring.position.set(0, 9 * S, 0); ring.rotation.x = Math.PI / 2; g.add(ring);
    } else if (p.landmark === 'ring') {
      var big = new THREE.Mesh(new THREE.TorusGeometry(5.5 * S, 0.45 * S, 10, 40), gold);
      big.position.y = 7 * S; g.add(big);
      var base = new THREE.Mesh(new THREE.CylinderGeometry(2.2 * S, 3.0 * S, 1.2 * S, 16), stone);
      base.position.y = 0.6 * S; g.add(base);
    } else {
      var rnd = mulberry(p.seed + 21);
      for (var j = 0; j < 14; j++) {
        var w = (0.8 + rnd() * 1.8) * S, hh = (2.5 + rnd() * 8) * S;
        var b = new THREE.Mesh(new THREE.BoxGeometry(w, hh, w), stone);
        b.position.set((rnd() - 0.5) * 34 * S, hh / 2, (rnd() - 0.5) * 22 * S - 6);
        g.add(b);
      }
      var glowRing = new THREE.Mesh(new THREE.TorusGeometry(7 * S, 0.2 * S, 8, 40), gold);
      glowRing.position.y = 9 * S; glowRing.rotation.x = Math.PI / 2; g.add(glowRing);
    }
    var u = p.landmarkAt, pt = curve.getPointAt(u), tan = curve.getTangentAt(u).normalize();
    var side = new THREE.Vector3().crossVectors(tan, UP).normalize().multiplyScalar(11.0 * S);
    g.position.copy(pt.clone().add(side));
    g.position.y = groundAt(g.position.x, g.position.z) - 0.12;
    landmarkPos.copy(g.position);
    g.lookAt(new THREE.Vector3(pt.x, pt.y, pt.z));
    landmarkGroup.add(g);
  }

  /* ---------------- character ---------------- */
  var charRobe, charHood, charSkin;
  var charStaff, charLantern, charLanternGlow;
  function buildCharacter() {
    charGroup = new THREE.Group();
    charRobe = new THREE.MeshStandardMaterial({ color: 0x1f6f6b, roughness: 0.92 });
    charHood = new THREE.MeshStandardMaterial({ color: 0x2a8079, roughness: 0.92 });
    charSkin = new THREE.MeshStandardMaterial({ color: 0xd9b98f, roughness: 0.95 });
    var cloakMat = new THREE.MeshStandardMaterial({ color: 0x175a58, roughness: 0.95 });
    var bootMat = new THREE.MeshStandardMaterial({ color: 0x3d3128, roughness: 1 });
    var goldMat = new THREE.MeshStandardMaterial({ color: 0xc9a24a, roughness: 0.45, metalness: 0.6,
      emissive: new THREE.Color(0x6b4f18), emissiveIntensity: 0.5 });

    // legs + boots (they swing while walking)
    legL = new THREE.Mesh(new THREE.CylinderGeometry(0.055, 0.05, 0.52, 8), charSkin);
    legL.geometry.translate(0, -0.26, 0); legL.position.set(0.105, 0.52, 0);
    legR = new THREE.Mesh(new THREE.CylinderGeometry(0.055, 0.05, 0.52, 8), charSkin);
    legR.geometry.translate(0, -0.26, 0); legR.position.set(-0.105, 0.52, 0);
    charGroup.add(legL, legR);
    var bootL = new THREE.Mesh(new THREE.BoxGeometry(0.11, 0.08, 0.19), bootMat);
    bootL.position.set(0, -0.50, 0.04); legL.add(bootL);
    var bootR = bootL.clone(); legR.add(bootR);

    // robe with a soft flare, and a cloak falling over the shoulders
    var body = new THREE.Mesh(new THREE.CylinderGeometry(0.185, 0.33, 0.98, 16), charRobe);
    body.position.y = 0.55; charGroup.add(body);
    var hem = new THREE.Mesh(new THREE.CylinderGeometry(0.33, 0.38, 0.14, 16), charRobe);
    hem.position.y = 0.06; charGroup.add(hem);
    var cloak = new THREE.Mesh(new THREE.CylinderGeometry(0.19, 0.44, 1.12, 16, 1, true), cloakMat);
    cloak.position.set(0, 0.66, -0.045); cloak.material.side = THREE.DoubleSide; charGroup.add(cloak);
    var shoulder = new THREE.Mesh(new THREE.SphereGeometry(0.215, 16, 12), cloakMat);
    shoulder.position.y = 1.14; shoulder.scale.set(1.05, 0.66, 0.92); charGroup.add(shoulder);

    // neck, head, hood with a soft point at the back
    var neck = new THREE.Mesh(new THREE.CylinderGeometry(0.05, 0.062, 0.10, 8), charSkin);
    neck.position.y = 1.24; charGroup.add(neck);
    var head = new THREE.Mesh(new THREE.SphereGeometry(0.125, 18, 14), charSkin);
    head.position.y = 1.38; head.scale.set(1, 1.08, 0.94); charGroup.add(head);
    var hood = new THREE.Mesh(new THREE.SphereGeometry(0.155, 18, 14, 0, Math.PI * 2, 0, Math.PI * 0.62), charHood);
    hood.position.set(0, 1.39, -0.005); hood.rotation.x = -0.14; charGroup.add(hood);
    var hoodTip = new THREE.Mesh(new THREE.ConeGeometry(0.085, 0.26, 10), charHood);
    hoodTip.position.set(0, 1.40, -0.12); hoodTip.rotation.x = -0.9; charGroup.add(hoodTip);

    // arms: left swings, right holds the lantern forward
    armL = new THREE.Mesh(new THREE.CylinderGeometry(0.045, 0.04, 0.58, 8), charRobe);
    armL.geometry.translate(0, -0.24, 0); armL.position.set(0.19, 1.10, 0);
    armR = new THREE.Mesh(new THREE.CylinderGeometry(0.045, 0.04, 0.58, 8), charRobe);
    armR.geometry.translate(0, -0.24, 0); armR.position.set(-0.19, 1.10, 0);
    charGroup.add(armL, armR);
    armR.rotation.x = -1.15;

    // the lantern in his hand
    charLantern = new THREE.Group();
    var cage = new THREE.Mesh(new THREE.CylinderGeometry(0.062, 0.062, 0.15, 8), goldMat);
    var flame = new THREE.Mesh(new THREE.SphereGeometry(0.045, 10, 8),
      new THREE.MeshStandardMaterial({ color: 0xfff0c0, emissive: new THREE.Color(0xffc36a), emissiveIntensity: 1.6, roughness: 0.3 }));
    var cap = new THREE.Mesh(new THREE.ConeGeometry(0.075, 0.06, 8), goldMat);
    cap.position.y = 0.10; var foot = new THREE.Mesh(new THREE.CylinderGeometry(0.07, 0.06, 0.03, 8), goldMat);
    foot.position.y = -0.09;
    charLanternGlow = new THREE.Sprite(new THREE.SpriteMaterial({ map: texGlow, color: 0xffc978,
      transparent: true, opacity: 0.85, depthWrite: false, blending: THREE.AdditiveBlending }));
    charLanternGlow.scale.set(1.1, 1.1, 1);
    charLantern.add(cage, flame, cap, foot, charLanternGlow);
    charLantern.position.set(-0.24, 0.72, 0.30);
    charGroup.add(charLantern);

    var blob = new THREE.Sprite(new THREE.SpriteMaterial({ map: texBlob, transparent: true, depthWrite: false, opacity: 0.42 }));
    blob.scale.set(1.05, 0.5, 1); blob.position.y = 0.01; charGroup.add(blob);
    scene.add(charGroup);
  }

  /* ---------- الشخصية: شريط ٨ إطارات، بيلبورد دايمًا في وش الكاميرا ---------- */
  var CHAR_FRAMES = 8, CHAR_H = 2.0, CHAR_BASELINE = 0.0455; // القاعدة عند y=420 من 440
  function loadCharacterSheets() {
    var loader = new THREE.TextureLoader();
    function grab(url, cb) {
      loader.load(url, function (t) {
        t.encoding = THREE.sRGBEncoding;
        t.wrapS = t.wrapT = THREE.ClampToEdgeWrapping;
        t.minFilter = THREE.LinearFilter; t.magFilter = THREE.LinearFilter;
        t.repeat.set(1 / CHAR_FRAMES, 1); t.offset.set(0, 0);
        cb(t);
      }, undefined, function () { });
    }
    grab('../char/character_day.png', function (t) {
      charSpriteD = makeCharSprite(t); charSpriteReady = true;
      if (charGroup) charGroup.visible = false;
      applyPalette();
    });
    grab('../char/character_night.png', function (t) {
      charSpriteN = makeCharSprite(t); charSpriteReady = true;
      if (charGroup) charGroup.visible = false;
      applyPalette();
    });
  }
  function makeCharSprite(t) {
    var m = new THREE.SpriteMaterial({ map: t, transparent: true, depthWrite: false, alphaTest: 0.02 });
    var sp = new THREE.Sprite(m);
    var ratio = (t.image.width / CHAR_FRAMES) / t.image.height;
    sp.scale.set(CHAR_H * ratio, CHAR_H, 1);
    sp.visible = false; scene.add(sp); return sp;
  }
  function driveCharacterSprite() {
    if (!charSpriteReady) return;
    var sp = W.night ? (charSpriteN || charSpriteD) : (charSpriteD || charSpriteN);
    if (!sp) return;
    if (charSpriteD) charSpriteD.visible = (sp === charSpriteD);
    if (charSpriteN) charSpriteN.visible = (sp === charSpriteN);
    var moving = W.vel > 0.0004;
    var frame = moving ? (Math.floor(W.walk * 1.2) % CHAR_FRAMES) : 0;
    sp.material.map.offset.x = frame / CHAR_FRAMES;
    sp.position.set(charGroup.position.x,
      charGroup.position.y + CHAR_H * 0.5 - CHAR_BASELINE * CHAR_H, charGroup.position.z);
  }

  /* ---------------- sky ---------------- */
  function buildSky() {
    var mat = new THREE.ShaderMaterial({
      side: THREE.BackSide, depthWrite: false, fog: false,
      uniforms: { top: { value: new THREE.Color(W.p.sky.top) }, bot: { value: new THREE.Color(W.p.sky.hor) } },
      vertexShader: 'varying vec3 vP; void main(){ vP=position; gl_Position=projectionMatrix*modelViewMatrix*vec4(position,1.0); }',
      fragmentShader: 'uniform vec3 top; uniform vec3 bot; varying vec3 vP;' +
        'void main(){ float h=normalize(vP).y; float t=smoothstep(-0.06,0.62,h);' +
        'gl_FragColor=vec4(mix(bot,top,t),1.0); }'
    });
    mat.toneMapped = false;
    sky = new THREE.Mesh(new THREE.SphereGeometry(300, 32, 20), mat);
    sky.frustumCulled = false; scene.add(sky);

    var sp = [], rnd = mulberry(19);
    for (var i = 0; i < 520; i++) {
      var th = rnd() * Math.PI * 2, ph = Math.acos(0.06 + rnd() * 0.94), r = 250;
      sp.push(Math.sin(ph) * Math.cos(th) * r, Math.cos(ph) * r * 0.9 + 10, Math.sin(ph) * Math.sin(th) * r);
    }
    var sg = new THREE.BufferGeometry();
    sg.setAttribute('position', new THREE.Float32BufferAttribute(sp, 3));
    stars = new THREE.Points(sg, new THREE.PointsMaterial({ color: 0xdfeaf2, size: 2, sizeAttenuation: false,
      transparent: true, opacity: 0, depthWrite: false, fog: false, toneMapped: false }));
    stars.frustumCulled = false; scene.add(stars);

    var rnd2 = mulberry(W.p.seed + 5);
    var az = (rnd2() - 0.5) * 1.5, elev = 0.16 + rnd2() * 0.34, dist = 235;
    var lx = Math.sin(az) * Math.cos(elev) * dist, ly = Math.sin(elev) * dist + 6, lz = -Math.cos(az) * Math.cos(elev) * dist;
    skyHalo = new THREE.Sprite(new THREE.SpriteMaterial({ map: texGlow, color: 0xffe6b0,
      transparent: true, opacity: 0.30, depthWrite: false, blending: THREE.AdditiveBlending, fog: false }));
    skyHalo.material.toneMapped = false;
    skyHalo.scale.set(120, 120, 1); skyHalo.position.set(lx, ly, lz); scene.add(skyHalo);
    glowSprite = new THREE.Sprite(new THREE.SpriteMaterial({ map: texGlow, color: 0xfff2cf,
      transparent: true, opacity: 0.95, depthWrite: false, blending: THREE.NormalBlending, fog: false }));
    glowSprite.material.toneMapped = false;
    glowSprite.scale.set(26, 26, 1); glowSprite.position.set(lx, ly, lz); scene.add(glowSprite);
  }

  function applyPalette() {
    var p = W.p, s = p.sky, night = W.night;
    sky.material.uniforms.top.value.setHex(night ? s.ntop : s.top);
    sky.material.uniforms.bot.value.setHex(night ? s.nhor : s.hor);
    var fog = night ? s.nfog : s.fog;
    scene.fog.color.setHex(fog);
    scene.fog.near = (night ? 30 : 55) * p.haze; scene.fog.far = (night ? 135 : 200) * p.haze;
    renderer.setClearColor(fog, 1);
    matStone.color.setHex(night ? 0xa89c82 : 0xded0b2);
    matGold.color.setHex(night ? 0xd8ae52 : p.gold);
    matGold.emissive.setHex(night ? 0xd8ae52 : p.gold);
    matGold.emissiveIntensity = night ? 0.95 : 0.35;
    charRobe.color.setHex(night ? 0x12545a : p.robe);
    charHood.color.setHex(night ? 0x196b6d : p.robe);
    charSkin.color.setHex(night ? 0xd6bc99 : 0xf1d5b3);
    hemi.color.setHex(s.hemiS); hemi.groundColor.setHex(s.hemiG);
    hemi.intensity = night ? 0.32 : 0.3;
    sunLight.intensity = night ? 0.28 : 1.15;
    sunLight.color.setHex(night ? 0x9fc4d6 : 0xffe2b0);
    glowSprite.material.color.setHex(night ? 0xe8f2fa : 0xfff2cf);
    glowSprite.material.opacity = 0.95;
    if (skyHalo) {
      skyHalo.material.color.setHex(night ? 0xa8c6d8 : 0xffe6b0);
      skyHalo.material.opacity = night ? 0.34 : 0.30;
    }
    stars.material.opacity = night ? p.stars : 0;
    var i;
    for (i = 0; i < seaClouds.length; i++) seaClouds[i].material.color.setHex(night ? 0xb9d4dd : 0xffffff);
    for (i = 0; i < nearClouds.length; i++) nearClouds[i].material.color.setHex(night ? 0xb9d4dd : 0xffffff);
    for (i = 0; i < lanternGlow.length; i++) lanternGlow[i].material.opacity = night ? 0.9 : 0.25;
  }

  /* ---------------- world rebuild ---------------- */
  function disposeGroup(g) {
    if (!g) return;
    scene.remove(g);
    g.traverse(function (o) {
      if (o.geometry) o.geometry.dispose();
      if (o.material) {
        var m = o.material;
        if (m.map && m.map !== texCloud && m.map !== texGlow && m.map !== texStone && m.map !== texBlob) m.map.dispose();
        m.dispose();
      }
    });
  }

  function applyWorld(p) {
    W.p = p;
    if (groundGroup) { disposeGroup(groundGroup); groundGroup = null; }
    if (pathGroup) { disposeGroup(pathGroup); pathGroup = null; }
    if (cloudGroup) { disposeGroup(cloudGroup); cloudGroup = null; }
    if (landmarkGroup) { disposeGroup(landmarkGroup); landmarkGroup = null; }
    lanternGlow = []; lanternGroups = []; seaClouds = []; nearClouds = [];
    cloudGroup = new THREE.Group(); landmarkGroup = new THREE.Group();
    buildCurve(p);
    buildGround(p);
    buildPath(p);
    buildLanterns(p);
    buildClouds(p);
    buildLandmark(p);
    // شريط ضباب ناعم على الأفق، عشان الخط الفاصل مايبقاش حاد
    for (var hi = 0; hi < 3; hi++) {
      var hz = new THREE.Sprite(new THREE.SpriteMaterial({ map: texGlow, color: W.night ? p.sky.nfog : p.sky.fog,
        transparent: true, opacity: 0.5 - hi * 0.12, depthWrite: false, fog: false }));
      hz.scale.set(360 - hi * 60, 58 - hi * 10, 1);
      hz.position.set(0, -4.5 - hi * 4, -150 - hi * 20);
      cloudGroup.add(hz);
    }
    scene.add(cloudGroup); scene.add(landmarkGroup);
    applyPalette();
  }

  /* ---------------- camera + loop ---------------- */
  var tmp = new THREE.Vector3(), tmpSide = new THREE.Vector3(), aim = new THREE.Vector3();

  function placeCharacter(dt) {
    var pt = curve.getPointAt(W.t);
    curve.getTangentAt(W.t, tanV);
    tmpSide.crossVectors(tanV, UP).normalize();
    var bob = Math.sin(W.walk * 2) * 0.045 * Math.min(1, W.vel * 6) + Math.sin(W.walk * 0.6) * 0.012;
    charGroup.position.set(pt.x, pt.y + 0.02 + bob, pt.z);
    charGroup.quaternion.setFromUnitVectors(new THREE.Vector3(0, 0, 1), new THREE.Vector3(tanV.x, 0, tanV.z).normalize());
    var amp = Math.min(1, W.vel * 5);
    var sw = Math.sin(W.walk * 2) * 0.42 * amp;
    armL.rotation.x = sw;
    armR.rotation.x = -1.15 + Math.sin(W.walk * 2 + 0.4) * 0.10 * amp;
    legL.rotation.x = -Math.sin(W.walk * 2) * 0.55 * amp;
    legR.rotation.x = Math.sin(W.walk * 2) * 0.55 * amp;
    if (charLantern) charLantern.position.y = 0.72 + Math.sin(W.walk * 2 + 0.4) * 0.02;
    tmp.copy(pt).addScaledVector(tanV, -11.4).addScaledVector(UP, 2.75).addScaledVector(tmpSide, 0.3);
    var k = 1 - Math.pow(0.0015, dt);
    camPos.lerp(tmp, k);
    aim.copy(pt).setY(pt.y + 2.05).addScaledVector(tanV, 9.5);
    if (landmarkPos.lengthSq() > 1) aim.lerp(landmarkPos, 0.22);
    camAim.lerp(aim, k);
    camera.position.copy(camPos);
    camera.lookAt(camAim);
  }

  var last = 0;
  function tick(now) {
    requestAnimationFrame(tick);
    if (!W.ready) return;
    var dt = Math.min(0.05, last ? (now - last) / 1000 : 0.016); last = now;
    var prev = W.t;
    W.t += (W.target - W.t) * (1 - Math.pow(0.0009, dt));
    if (Math.abs(W.target - W.t) < 0.00002) W.t = W.target;
    W.vel = Math.abs(W.t - prev) / Math.max(dt, 0.0001);
    W.walk += dt * (2.2 + W.vel * 90);
    placeCharacter(dt);
    driveCharacterSprite();
    for (var li = 0; li < lanternGroups.length; li++) {
      var lg = lanternGroups[li];
      tmp.copy(lg.position).project(camera);
      lg.visible = !(tmp.z < 1 && tmp.y < -0.55);
    }
    var ts = now / 1000, i;
    for (i = 0; i < seaClouds.length; i++) {
      var s = seaClouds[i];
      s.position.x = s.userData.base + Math.sin(ts * s.userData.drift + i) * 1.6 * W.p.wind;
    }
    for (i = 0; i < nearClouds.length; i++) {
      var s2 = nearClouds[i];
      s2.position.x = s2.userData.base + Math.sin(ts * s2.userData.drift + i * 1.7) * 0.9 * W.p.wind;
    }
    for (i = 0; i < lanternGlow.length; i++)
      lanternGlow[i].material.opacity = (W.night ? 0.9 : 0.25) * (0.86 + 0.14 * Math.sin(ts * 1.7 + i));
    renderer.render(scene, camera);

    if (dt > 0.024) W.slow++; else if (W.slow > 0) W.slow--;
    W.frames++;
    if (!W.degraded && W.frames > 90 && W.slow > 45) {
      W.degraded = true; renderer.setPixelRatio(1);
      for (var j = 0; j < nearClouds.length; j += 2) nearClouds[j].visible = false;
      for (var j2 = 0; j2 < seaClouds.length; j2 += 3) seaClouds[j2].visible = false;
      report('onDegrade', 'lite');
    }
  }

  function report(fn, v) { try { if (window.Android && window.Android[fn]) window.Android[fn](v); } catch (e) { } }

  function init() {
    var holder = document.getElementById('gl');
    renderer = new THREE.WebGLRenderer({ antialias: true, alpha: false, powerPreference: 'high-performance' });
    renderer.setPixelRatio(Math.min(window.devicePixelRatio || 1, 2));
    renderer.setSize(holder.clientWidth, holder.clientHeight, false);
    renderer.outputEncoding = THREE.sRGBEncoding;
    holder.appendChild(renderer.domElement);

    scene = new THREE.Scene();
    scene.fog = new THREE.Fog(W.p.sky.fog, 22, 135);
    camera = new THREE.PerspectiveCamera(50, holder.clientWidth / holder.clientHeight, 0.1, 500);
    renderer.toneMapping = THREE.ACESFilmicToneMapping;
    renderer.toneMappingExposure = 0.78;
    clock = new THREE.Clock();

    texCloud = cloudTex(); texGlow = glowTex(); texStone = stoneTex(); texBlob = blobTex();
    hemi = new THREE.HemisphereLight(W.p.sky.hemiS, W.p.sky.hemiG, 0.95); scene.add(hemi);
    sunLight = new THREE.DirectionalLight(0xffe2b0, 1.15); sunLight.position.set(-22, 26, -4); scene.add(sunLight);

    buildSky();
    buildCharacter();
    loadCharacterSheets();
    applyWorld(W.p);

    var p0 = curve.getPointAt(W.t);
    curve.getTangentAt(W.t, tanV);
    camPos.copy(p0).addScaledVector(tanV, -11.4).addScaledVector(UP, 2.75);
    camAim.copy(p0).setY(p0.y + 2.05).addScaledVector(tanV, 9.5);
    camera.position.copy(camPos); camera.lookAt(camAim);

    W.ready = true;
    window.addEventListener('resize', onResize);
    onResize();
    requestAnimationFrame(tick);
    report('onReady', '');
  }

  function onResize() {
    var holder = document.getElementById('gl');
    if (!holder || !renderer) return;
    camera.aspect = holder.clientWidth / holder.clientHeight;
    camera.updateProjectionMatrix();
    renderer.setSize(holder.clientWidth, holder.clientHeight, false);
  }

  window.HASNA = {
    init: init,
    setNight: function (n) { W.night = !!n; if (W.ready) applyPalette(); },
    setStep: function (step) {
      var f = Math.max(0, Math.min(1, (step || 0) / 100));
      W.target = 0.06 + 0.88 * f;
    },
    setWorld: function (stage, dayNumber) {
      var idx = worldIndexFor(stage, dayNumber);
      W.stage = stage;
      if (W.ready) applyWorld(worldParams(idx)); else W.p = worldParams(idx);
      return idx;
    },
    hideClouds: function (v) { if (cloudGroup) cloudGroup.visible = !v; },
    dbg: function () {
      var out = [];
      scene.traverse(function (o) {
        if (o.isMesh && o.geometry && o.geometry.getAttribute('position') && o.geometry.getAttribute('position').count > 3000) {
          var ca = o.geometry.getAttribute('color');
          out.push({ n: o.geometry.getAttribute('position').count,
            col: o.material.color ? o.material.color.getHexString() : null,
            vc: !!o.material.vertexColors,
            c0: ca ? [ca.getX(0).toFixed(3), ca.getY(0).toFixed(3), ca.getZ(0).toFixed(3)] : null,
            fog: o.material.fog, op: o.material.opacity, tr: o.material.transparent });
        }
      });
      return { ground: W.p.sky.ground, night: W.night, meshes: out };
    },
    snap: function () {
      if (!W.ready) return;
      placeCharacter(1.0);
      driveCharacterSprite();
      camPos.copy(tmp); camAim.copy(aim);
      camera.position.copy(camPos); camera.lookAt(camAim);
    },
    worldInfo: function () {
      var p = W.p;
      return { index: p.index, terrain: p.terrain, landmark: p.landmark, clouds: seaClouds.length };
    },
    stats: function () {
      return { t: W.t, target: W.target, degraded: W.degraded, frames: W.frames,
        calls: renderer ? renderer.info.render.calls : 0, tris: renderer ? renderer.info.render.triangles : 0 };
    }
  };
  window.addEventListener('error', function (e) { report('onFail', String(e && e.message)); });
})();
