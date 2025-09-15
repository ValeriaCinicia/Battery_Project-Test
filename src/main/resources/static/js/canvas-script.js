// Variabili globali accessibili da tutte le funzioni
let lines = [];
let misure = [];
let angoli = [];
let vertici = [];
let misure_px = [];
//let misure_cm = [];
let misure_mm = [];

// --- ZOOM & FOGLIO (mm) ---
let zoom = 1;
let viewX = 0, viewY = 0;      // PAN (in px schermo)
let baseToScreen = 1;

const SHOW_SHEET_BORDER = false;

const PAPER_W_MM = 300; 
const PAPER_H_MM = 200; 
let PAPER_W_PX = 0;
let PAPER_H_PX = 0;

const ZOOM_MIN = 0.05;         // 5%
const ZOOM_MAX = 6.00;         // 600%
const ZOOM_STEP = 0.05;        // step +/- più comodo

const LABEL_OFFSET_SCR_PX = 12; // distanza etichetta dalla linea (px schermo)

const HANDLE_RADIUS_SCR       = 6;   // px schermo
const ERASER_THRESHOLD_SCR    = 8;   // px schermo
const SNAP_THRESHOLD_SCR      = 15;  // px schermo

const GRID_MM = 5;            // passo griglia in millimetri
const DOT_RADIUS_SCR = 1.5;   // raggio puntino in px schermo
const DOT_COLOR = 'rgba(64,0,128,0.12)'; // grigio/viola molto tenue
const MIN_SPACING_SCR = 8;    // distanza minima tra puntini (px schermo) per evitare overload a zoom molto piccoli

// Panning con mouse/spacebar
let isPanning = false;
let panStartSX = 0, panStartSY = 0;
let panStartViewX = 0, panStartViewY = 0;
let spaceDown = false;

// === LISTENER AL CARICAMENTO DEL DOM ===
document.addEventListener("DOMContentLoaded", function () {
    function measureCssPPI() {
      const probe = document.createElement('div');
      probe.style.width = '1in';             // 1 pollice CSS
      probe.style.position = 'absolute';
      probe.style.visibility = 'hidden';
      document.body.appendChild(probe);
      const ppi = probe.getBoundingClientRect().width; // px effettivi
      probe.remove();
      return ppi;
    }

  const canvas = document.getElementById("myCanvas");
  const ctx = canvas.getContext("2d");
  const form =
    document.querySelector('form[action="/genera-progetti"]') ||
    document.getElementById('genForm') ||
    document.querySelector('form');
  let isEraser = false;
  let isDrawing = false;
  let startX = 0, startY = 0, tempX = 0, tempY = 0;
  //const CM_PER_PIXEL = 0.026458;
  //const CM_PER_PIXEL = 2.54 / measureCssPPI();
  const MM_PER_PIXEL = 25.4 / measureCssPPI();
  
  // px per mm (utile per dimensioni foglio in px)
  const PX_PER_MM = 1 / MM_PER_PIXEL;

  // Calcolo dimensioni del foglio nello spazio modello (px indipendenti dallo zoom)
  PAPER_W_PX = PAPER_W_MM * PX_PER_MM;
  PAPER_H_PX = PAPER_H_MM * PX_PER_MM;

  // **Fit to canvas**: calcolo zoom che fa stare il foglio nel canvas
  function computeFitZoom(){
    const pad = 16; // padding visivo
    const zx = (canvas.width  - 2*pad) / PAPER_W_PX;
    const zy = (canvas.height - 2*pad) / PAPER_H_PX;
    return Math.min(zx, zy);
  }
  baseToScreen = computeFitZoom();
  zoom = baseToScreen; // avvio in modalità "fit"

  // UI Zoom
  const zoomSlider  = document.getElementById('zoomSlider');
  const zoomPercent = document.getElementById('zoomPercent');
  const zoomInBtn   = document.getElementById('zoomInBtn');
  const zoomOutBtn  = document.getElementById('zoomOutBtn');

  function refreshZoomUI(){
    if (!zoomPercent || !zoomSlider) return;
    const pct = Math.round(zoom * 100);
    zoomPercent.textContent = pct;
    zoomSlider.value = Math.min(300, Math.max(10, pct));
  }

  if (zoomSlider) {
    zoomSlider.addEventListener('input', () => {
      const pct = parseInt(zoomSlider.value, 10);
      setZoom(pct / 100);
    });
  }
  if (zoomInBtn)  zoomInBtn.addEventListener('click', () => setZoom(Math.min(ZOOM_MAX, zoom + ZOOM_STEP)));
  if (zoomOutBtn) zoomOutBtn.addEventListener('click', () => setZoom(Math.max(ZOOM_MIN, zoom - ZOOM_STEP)));

  // Imposta zoom e ridisegna
  function setZoom(newZ, anchorScreenX = canvas.width/2, anchorScreenY = canvas.height/2){
    const oldZ = zoom;
    newZ = Math.min(ZOOM_MAX, Math.max(ZOOM_MIN, newZ));
    if (newZ === oldZ) return;

    // mantieni fermo il punto sotto l’ancora
    const ax = anchorScreenX, ay = anchorScreenY;
    viewX = ax - (ax - viewX) * (newZ / oldZ);
    viewY = ay - (ay - viewY) * (newZ / oldZ);

    zoom = newZ;
    refreshZoomUI();
    redrawAll();
  }

  //FUNZIONE PER SFONDO PUNTINATO ADATTIVO
  function drawDottedBackground() {
    // Siamo in identità qui (lo chiamiamo dopo il clear e PRIMA dello scale)
    const spacingModel = GRID_MM * PX_PER_MM;      // passo griglia in spazio modello (px modello)
    const spacingScr    = spacingModel * zoom;     // passo griglia in px schermo

    // LOD: se il passo a schermo diventa troppo fitto, salta dei punti
    const mul = spacingScr < MIN_SPACING_SCR ? Math.ceil(MIN_SPACING_SCR / spacingScr) : 1;
    const step = spacingModel * mul;

    // Limiti visibili in spazio modello
    const tl = fromScreen(0, 0);
    const br = fromScreen(canvas.width, canvas.height);

    // Allinea ai multipli della griglia
    const startX = Math.floor(tl.x / step) * step;
    const startY = Math.floor(tl.y / step) * step;

    ctx.save();
    ctx.setTransform(1,0,0,1,0,0); // identità (stiamo disegnando in coordinate schermo)
    ctx.fillStyle = DOT_COLOR;

    for (let x = startX; x <= br.x; x += step) {
      for (let y = startY; y <= br.y; y += step) {
        const s = toScreen(x, y); // -> px schermo
        // clip veloce
        if (s.x < -DOT_RADIUS_SCR || s.x > canvas.width + DOT_RADIUS_SCR) continue;
        if (s.y < -DOT_RADIUS_SCR || s.y > canvas.height + DOT_RADIUS_SCR) continue;

        ctx.beginPath();
        ctx.arc(s.x, s.y, DOT_RADIUS_SCR, 0, Math.PI * 2);
        ctx.fill();
      }
    }
    ctx.restore();
  }

  // Inizializza UI
  refreshZoomUI();

  function fromScreen(sx, sy){ return { x: (sx - viewX) / zoom, y: (sy - viewY) / zoom }; }
  function toScreen(mx, my){   return { x: mx * zoom + viewX,   y: my * zoom + viewY   }; }

  const snapThreshold = 15;
  let selectedLine = null;
  let selectedPoint = null;

  // === EVENTI CANVAS ===
  canvas.addEventListener("mousedown", (e) => {
    // PAN: tasto centrale o spacebar + tasto sinistro
    if (e.button === 1 || (spaceDown && e.button === 0)) {
      isPanning = true;
      panStartSX = e.offsetX; panStartSY = e.offsetY;
      panStartViewX = viewX;  panStartViewY = viewY;
      canvas.style.cursor = "grabbing";
      return;
    }

const { x, y } = fromScreen(e.offsetX, e.offsetY);

  if (isEraser) {
    const threshold = ERASER_THRESHOLD_SCR / zoom;   // <— scala con zoom
    for (let i = 0; i < lines.length; i++) {
      const line = lines[i];
      if (isPointNearLine(x, y, line.x1, line.y1, line.x2, line.y2, threshold)) {
        lines.splice(i, 1);
        rebuildStateFromLines();
        redrawAll();
        return;
      }
    }
  } else {
    const handleRadius = HANDLE_RADIUS_SCR / zoom;   // <— scala con zoom
    const shared = [];

    for (const line of lines) {
      if (distance(x, y, line.x1, line.y1) <= handleRadius) shared.push({ line, point: 'start' });
      if (distance(x, y, line.x2, line.y2) <= handleRadius) shared.push({ line, point: 'end' });
    }

    if (shared.length > 0) {
      selectedLine = shared;
      selectedPoint = { x, y };
      return;
    }

    isDrawing = true;
    startX = tempX = x;
    startY = tempY = y;
  }
});


  canvas.addEventListener("mousemove", (e) => {
    if (isPanning) {
      // aggiorna pan in px schermo
      viewX = panStartViewX + (e.offsetX - panStartSX);
      viewY = panStartViewY + (e.offsetY - panStartSY);
      redrawAll();
      return;
    }

    const { x, y } = fromScreen(e.offsetX, e.offsetY);

    if (Array.isArray(selectedLine)) {
      for (const { line, point } of selectedLine) {
        if (point === 'start') { line.x1 = x; line.y1 = y; }
        else { line.x2 = x; line.y2 = y; }
      }
      rebuildStateFromLines();
      redrawAll();
      return;
    }

    if (selectedLine && selectedPoint) {
      redrawAll();
      return;
    }

    if (!isDrawing || isEraser) return;

    tempX = x;
    tempY = y;
    redrawAll();
    drawLine(startX, startY, tempX, tempY, false);
  });


  canvas.addEventListener("mouseup", (e) => {
    if (isPanning) {
      isPanning = false;
      canvas.style.cursor = "crosshair";
      return;
    }

    if (selectedLine && selectedPoint) {
      selectedLine = null;
      selectedPoint = null;
      return;
    }

if (!isDrawing || isEraser) return;
  isDrawing = false;

  const { x: ex, y: ey } = fromScreen(e.offsetX, e.offsetY);
  let endX = ex, endY = ey;

  const snapPx = SNAP_THRESHOLD_SCR / zoom; // <— scala con zoom

  const snapStart = findClosestVertex(startX, startY, lines, snapPx);
  if (snapStart) { startX = snapStart.x; startY = snapStart.y; }

  const snapEnd = findClosestVertex(endX, endY, lines, snapPx);
  if (snapEnd) { endX = snapEnd.x; endY = snapEnd.y; }

  if (startX === endX && startY === endY) return;

  lines.push({ x1: startX, y1: startY, x2: endX, y2: endY });
  rebuildStateFromLines();
  redrawAll();
});

  document.addEventListener('keydown', e => {
    if (e.code === 'Space') {
      spaceDown = true;
      e.preventDefault();
      if (!isPanning) canvas.style.cursor = 'grab';
    }
  });
  document.addEventListener('keyup', e => {
    if (e.code === 'Space') {
      spaceDown = false;
      e.preventDefault();
      if (!isPanning) canvas.style.cursor = 'crosshair';
    }
  });

  function rebuildStateFromLines() {
    misure.length = 0;
    misure_px.length = 0;
    //misure_cm.length = 0; // la manteniamo per retro-compatibilità lato server
    misure_mm.length = 0; // nuovo
    vertici.length = 0;

    for (const line of lines) {
      const lenPx = distance(line.x1, line.y1, line.x2, line.y2);
      const lenMm = lenPx * MM_PER_PIXEL;
      //const lenCm = lenMm / 10;

      // retro-compatibilità: "misure" resta in pixel
      misure.push(lenPx.toFixed(2));

      // nuovi arrays
      misure_px.push(lenPx.toFixed(2));
      misure_mm.push(lenMm.toFixed(1)); // di solito 0.1 mm è abbastanza
      //misure_cm.push(lenCm.toFixed(2)); // opzionale: utile se il backend usa ancora i cm

      addVertex(line.x1, line.y1);
      addVertex(line.x2, line.y2);
    }
}


  function addVertex(x, y) {
    const EPSILON = 3;
    const exists = vertici.some(v => distance(v.x, v.y, x, y) < EPSILON);
    if (!exists) vertici.push({ x, y });
  }

  function findClosestVertex(x, y, lines, threshold) {
    let closest = null;
    let minDist = threshold;
    for (const line of lines) {
      const points = [ [line.x1, line.y1], [line.x2, line.y2] ];
      for (const [px, py] of points) {
        const d = distance(x, y, px, py);
        if (d < minDist) {
          minDist = d;
          closest = { x: px, y: py };
        }
      }
    }
    return closest;
  }

  function redrawAll() {
    ctx.setTransform(1,0,0,1,0,0);
    ctx.clearRect(0, 0, canvas.width, canvas.height);

// ⬇️ sfondo puntinato
  drawDottedBackground();

    // pan + zoom
    ctx.setTransform(zoom, 0, 0, zoom, viewX, viewY);

    // bordo foglio (0,0)-(PAPER_W_PX,PAPER_H_PX) nello spazio modello
// (facoltativo) bordo foglio — disattivato di default
if (SHOW_SHEET_BORDER) {
  ctx.save();
  ctx.strokeStyle = "#888";
  ctx.lineWidth = 1 / zoom;
  ctx.strokeRect(0, 0, PAPER_W_PX, PAPER_H_PX);
  ctx.restore();
}

    // disegni
    for (const line of lines) drawLine(line.x1, line.y1, line.x2, line.y2, true);

    // angoli
    angoli.length = 0;
    for (let i = 0; i < lines.length - 1; i++) {
      for (let j = i + 1; j < lines.length; j++) {
        if (linesSharePoint(lines[i], lines[j])) {
          const angle = angleBetweenLines(lines[i], lines[j]);
          angoli.push(parseFloat(angle));
          const intersection = getSharedPoint(lines[i], lines[j]);
          ctx.fillStyle = 'rgb(64, 0, 128)';
          ctx.font = `${14/zoom}px Arial`;
          ctx.fillText(angle + "°", intersection.x + 10, intersection.y - 10);
        }
      }
    }
  }

  function fitToSheet() {
    baseToScreen = computeFitZoom();
    zoom = baseToScreen;
    centerView();
    refreshZoomUI();
    redrawAll();
  }
  window.fitToSheet = fitToSheet;

  window.fitToDrawing = () => {
    if (lines.length === 0) { fitToSheet(); return; }
    // bbox del disegno nello spazio modello
    let minX = Infinity, minY = Infinity, maxX = -Infinity, maxY = -Infinity;
    for (const l of lines) {
      minX = Math.min(minX, l.x1, l.x2);
      minY = Math.min(minY, l.y1, l.y2);
      maxX = Math.max(maxX, l.x1, l.x2);
      maxY = Math.max(maxY, l.y1, l.y2);
    }
    const pad = 16 / Math.max(zoom, 0.0001); // padding modello
    const w = (maxX - minX) + 2*pad;
    const h = (maxY - minY) + 2*pad;

    const zx = (canvas.width  - 32) / w;
    const zy = (canvas.height - 32) / h;
    zoom = Math.min(ZOOM_MAX, Math.max(ZOOM_MIN, Math.min(zx, zy)));

    // centra bbox
    const sc = toScreen(minX + w/2, minY + h/2);
    viewX += (canvas.width/2 - sc.x);
    viewY += (canvas.height/2 - sc.y);

    refreshZoomUI();
    redrawAll();
  };



  function drawLine(x1, y1, x2, y2, showLength) {
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.strokeStyle = "black";
    ctx.lineWidth = 2 / zoom; // spessore coerente allo zoom
    ctx.stroke();

    // punti
    ctx.fillStyle = "purple";
    const r = 4 / zoom;
    ctx.beginPath(); ctx.arc(x1, y1, r, 0, 2*Math.PI); ctx.fill();
    ctx.beginPath(); ctx.arc(x2, y2, r, 0, 2*Math.PI); ctx.fill();

if (showLength) {
  const dx = x2 - x1, dy = y2 - y1;
  const len = Math.hypot(dx, dy) || 1;
  const mm  = (len * MM_PER_PIXEL).toFixed(1);

  // punto medio (spazio modello)
  const mx = (x1 + x2) / 2;
  const my = (y1 + y2) / 2;

  // normale unitaria (perpendicolare)
  const nx = -dy / len;
  const ny =  dx / len;

  // offset in spazio modello corrispondente a LABEL_OFFSET_SCR_PX a schermo
  const o = LABEL_OFFSET_SCR_PX / zoom;

  const tx = mx + nx * o;
  const ty = my + ny * o;

  ctx.save();
  ctx.font = `${14/zoom}px Arial`;
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.fillText(`${mm} mm`, tx, ty);
  ctx.restore();
}

  }


  function distance(x1, y1, x2, y2) {
    return Math.hypot(x2 - x1, y2 - y1);
  }

  function isPointNearLine(px, py, x1, y1, x2, y2, threshold) {
    const A = px - x1, B = py - y1, C = x2 - x1, D = y2 - y1;
    const dot = A * C + B * D;
    const len_sq = C * C + D * D;
    const param = len_sq !== 0 ? dot / len_sq : -1;
    let xx = x1, yy = y1;
    if (param > 0 && param < 1) { xx = x1 + param * C; yy = y1 + param * D; }
    else if (param >= 1) { xx = x2; yy = y2; }
    return distance(px, py, xx, yy) <= threshold;
  }

  function linesSharePoint(l1, l2) {
    const epsilon = 5;
    return (
      distance(l1.x1, l1.y1, l2.x1, l2.y1) < epsilon ||
      distance(l1.x1, l1.y1, l2.x2, l2.y2) < epsilon ||
      distance(l1.x2, l1.y2, l2.x1, l2.y1) < epsilon ||
      distance(l1.x2, l1.y2, l2.x2, l2.y2) < epsilon
    );
  }

  function getSharedPoint(l1, l2) {
    const points1 = [{ x: l1.x1, y: l1.y1 }, { x: l1.x2, y: l1.y2 }];
    const points2 = [{ x: l2.x1, y: l2.y1 }, { x: l2.x2, y: l2.y2 }];
    for (const p1 of points1) {
      for (const p2 of points2) {
        if (distance(p1.x, p1.y, p2.x, p2.y) < 5) return p1;
      }
    }
    return { x: (l1.x2 + l2.x2) / 2, y: (l1.y2 + l2.y2) / 2 };
  }


  function angleBetweenLines(l1, l2) {
    const shared = getSharedPoint(l1, l2);
    const other1 = (distance(shared.x, shared.y, l1.x1, l1.y1) < 1) ? { x: l1.x2, y: l1.y2 } : { x: l1.x1, y: l1.y1 };
    const other2 = (distance(shared.x, shared.y, l2.x1, l2.y1) < 1) ? { x: l2.x2, y: l2.y2 } : { x: l2.x1, y: l2.y1 };
    const v1 = { x: other1.x - shared.x, y: other1.y - shared.y };
    const v2 = { x: other2.x - shared.x, y: other2.y - shared.y };
    const dot = v1.x * v2.x + v1.y * v2.y;
    const mag1 = Math.hypot(v1.x, v1.y);
    const mag2 = Math.hypot(v2.x, v2.y);
    return (Math.acos(Math.min(Math.max(dot / (mag1 * mag2), -1), 1)) * 180 / Math.PI).toFixed(1);
  }

  window.setPenMode = () => { isEraser = false; };
  window.toggleEraser = () => { isEraser = true; };
  window.clearCanvas = () => {
    lines.length = 0; misure.length = 0; angoli.length = 0; vertici.length = 0;

    // reset trasformazione prima di pulire
    ctx.setTransform(1,0,0,1,0,0);
    ctx.clearRect(0, 0, canvas.width, canvas.height);

    document.getElementById("disegnoJsonField").value = '';
    redrawAll(); // ridisegna (sarà vuoto, ma reimposta le trasformazioni corrette)
  };

  window.undoLastLine = () => {
    if (lines.length > 0) lines.pop();
    rebuildStateFromLines();
    redrawAll();
  };

  function centerView(){
    viewX = (canvas.width  - PAPER_W_PX * zoom) / 2;
    viewY = (canvas.height - PAPER_H_PX * zoom) / 2;
  }

  // dopo: baseToScreen = computeFitZoom(); zoom = baseToScreen;
  centerView();
  refreshZoomUI();
  redrawAll();

  // ==== INVIO ====
  form.addEventListener("submit", function (e) {
    const canvasErrorDiv = document.getElementById("canvasError");
    const isShapeClosed = () => {
      if (lines.length < 3) return false;
      const adjacency = new Map();
      const key = (x, y) => `${Math.round(x)},${Math.round(y)}`;
      for (const line of lines) {
        const k1 = key(line.x1, line.y1), k2 = key(line.x2, line.y2);
        if (!adjacency.has(k1)) adjacency.set(k1, []);
        if (!adjacency.has(k2)) adjacency.set(k2, []);
        adjacency.get(k1).push(k2);
        adjacency.get(k2).push(k1);
      }
      for (const neighbors of adjacency.values()) {
        if (neighbors.length !== 2) return false;
      }
      const visited = new Set();
      const dfs = (node, parent) => {
        visited.add(node);
        for (const n of adjacency.get(node)) {
          if (n !== parent && !visited.has(n)) dfs(n, node);
        }
      };
      dfs([...adjacency.keys()][0], null);
      return visited.size === adjacency.size;
    };

    if (!isShapeClosed()) {
      e.preventDefault();
      canvasErrorDiv.textContent = "You must draw a closed shape with at least 3 lines and 3 vertices.";
      canvasErrorDiv.style.display = "block";
      return;
    } else {
      canvasErrorDiv.style.display = "none";
    }

// Flip rispetto al foglio (spazio modello), non rispetto al canvas
const convertedLines = lines.map(line => ({
  x1: line.x1,
  y1: PAPER_H_PX - line.y1,
  x2: line.x2,
  y2: PAPER_H_PX - line.y2
}));



    const drawingData = {
      timestamp: new Date().toISOString(),
      originalLines: [...lines],
      convertedLines: convertedLines,
      misure: [...misure],
      angoli: [...angoli],
      vertici: [...vertici]
    };

const fullJson = {
  disegno: {
    // Nuovo: scala in millimetri per pixel
    scale_mm_per_px: MM_PER_PIXEL,

    // (Opzionale ma utile per retro-compatibilità se il backend lo usava)
    scale_cm_per_px: MM_PER_PIXEL / 10,

    lines: convertedLines,

    // retro-compat: misure in pixel
    misure: [...misure],

    // chiavi esplicite
    misure_px: [...misure_px],
    misure_mm: [...misure_mm],
    //misure_cm: [...misure_cm], // opzionale

    angoli: [...angoli],
    vertici: [...vertici]
  }
};
const hidden =
  form.querySelector('input[name="disegnoJson"]') ||
  document.getElementById('disegnoJson') ||
  document.getElementById('disegnoJsonField');

if (!hidden) {
  console.error('Hidden "disegnoJson" non trovato – annullo submit.');
  e.preventDefault();
  return;
}

hidden.value = JSON.stringify(fullJson);


    /*const fullJson = {
      disegno: {
        lines: convertedLines,
        misure: [...misure],
        angoli: [...angoli],
        vertici: [...vertici]
      }
    };
    document.getElementById("disegnoJsonField").value = JSON.stringify(fullJson);*/
  });
  
});
