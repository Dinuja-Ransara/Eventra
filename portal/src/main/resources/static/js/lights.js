// Draws soft strings of small festival lights (no photo files)
(function () {
  const W = 1400, H = 900;
  function draw(dark) {
    const c = document.createElement("canvas");
    c.width = W; c.height = H;
    const g = c.getContext("2d");
    let seed = 11;
    const rnd = () => (seed = seed * 16807 % 2147483647) / 2147483647;
    function dot(x, y, r, alpha) {
      const colors = dark ? ["255,214,150", "255,178,94", "255,233,196"] : ["214,160,70", "232,150,80", "201,166,100"];
      const col = colors[Math.floor(rnd() * 3)];
      const f = g.createRadialGradient(x, y, 0, x, y, r);
      f.addColorStop(0, `rgba(${col},${alpha})`);
      f.addColorStop(0.65, `rgba(${col},${alpha * 0.8})`);
      f.addColorStop(1, `rgba(${col},0)`);
      g.fillStyle = f;
      g.beginPath(); g.arc(x, y, r, 0, 7); g.fill();
    }
    g.globalCompositeOperation = dark ? "lighter" : "source-over";
    // [start height, sag, spacing, dot size, strength]
    [[30, 60, 46, 8, .5], [150, 130, 34, 9, .42], [250, 170, 26, 8, .34], [560, 110, 40, 7, .26], [700, 150, 30, 8, .22]]
      .forEach(([y, sag, gap, r, a]) => {
        for (let x = 0; x <= W; x += gap) {
          const t = x / W;
          dot(x + rnd() * 8, y + sag * 4 * t * (1 - t) + rnd() * 8, r * (0.7 + rnd() * 0.7), dark ? a * (0.6 + rnd() * 0.6) : a * 0.5);
        }
      });
    return `url(${c.toDataURL()})`;
  }
  document.documentElement.style.setProperty("--lights-dark", draw(true));
  document.documentElement.style.setProperty("--lights-light", draw(false));
})();
