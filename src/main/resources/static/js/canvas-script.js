// Variabili globali accessibili da tutte le funzioni
let lines = [];
let misure = [];
let angoli = [];
let vertici = [];
let misure_px = [];
//let misure_cm = [];
let misure_mm = [];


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
  const form = document.querySelector("form");
  let isEraser = false;
  let isDrawing = false;
  let startX = 0, startY = 0, tempX = 0, tempY = 0;
  //const CM_PER_PIXEL = 0.026458;
  //const CM_PER_PIXEL = 2.54 / measureCssPPI();
  const MM_PER_PIXEL = 25.4 / measureCssPPI();
  const snapThreshold = 15;
  let selectedLine = null;
  let selectedPoint = null;

  // === EVENTI CANVAS ===
  canvas.addEventListener("mousedown", (e) => {
    const x = e.offsetX;
    const y = e.offsetY;

    if (isEraser) {
      const threshold = 8;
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
      const handleRadius = 6;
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
    const x = e.offsetX;
    const y = e.offsetY;

    if (Array.isArray(selectedLine)) {
      for (const { line, point } of selectedLine) {
        if (point === 'start') {
          line.x1 = x;
          line.y1 = y;
        } else {
          line.x2 = x;
          line.y2 = y;
        }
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
    if (selectedLine && selectedPoint) {
      selectedLine = null;
      selectedPoint = null;
      return;
    }

    if (!isDrawing || isEraser) return;
    isDrawing = false;

    let endX = e.offsetX;
    let endY = e.offsetY;

    const snapStart = findClosestVertex(startX, startY, lines, snapThreshold);
    if (snapStart) {
      startX = snapStart.x;
      startY = snapStart.y;
    }
    const snapEnd = findClosestVertex(endX, endY, lines, snapThreshold);
    if (snapEnd) {
      endX = snapEnd.x;
      endY = snapEnd.y;
    }

    if (startX === endX && startY === endY) return;

    lines.push({ x1: startX, y1: startY, x2: endX, y2: endY });
    rebuildStateFromLines();
    redrawAll();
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
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    for (const line of lines) drawLine(line.x1, line.y1, line.x2, line.y2, true);
    angoli.length = 0;
    for (let i = 0; i < lines.length - 1; i++) {
      for (let j = i + 1; j < lines.length; j++) {
        if (linesSharePoint(lines[i], lines[j])) {
          const angle = angleBetweenLines(lines[i], lines[j]);
          angoli.push(parseFloat(angle));
          const intersection = getSharedPoint(lines[i], lines[j]);
          ctx.fillStyle = 'rgb(64, 0, 128)';
          ctx.font = "14px Arial";
          ctx.fillText(angle + "°", intersection.x + 10, intersection.y - 10);
        }
      }
    }
  }

  function drawLine(x1, y1, x2, y2, showLength) {
    ctx.beginPath();
    ctx.moveTo(x1, y1);
    ctx.lineTo(x2, y2);
    ctx.strokeStyle = "black";
    ctx.lineWidth = 2;
    ctx.stroke();
    ctx.fillStyle = "purple";
    ctx.beginPath(); ctx.arc(x1, y1, 4, 0, 2 * Math.PI); ctx.fill();
    ctx.beginPath(); ctx.arc(x2, y2, 4, 0, 2 * Math.PI); ctx.fill();
    ctx.font = "14px Arial";
	if (showLength) {
	    const dx = x2 - x1, dy = y2 - y1;
	    const mm = (Math.sqrt(dx*dx + dy*dy) * MM_PER_PIXEL).toFixed(1);
	    ctx.fillText(`${mm} mm`, (x1 + x2)/2 + 5, (y1 + y2)/2 - 5);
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
    for (let p1 of points1) {
      for (let p2 of points2) {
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
    ctx.clearRect(0, 0, canvas.width, canvas.height);
    document.getElementById("disegnoJsonField").value = '';
  };
  window.undoLastLine = () => {
    if (lines.length > 0) lines.pop();
    rebuildStateFromLines();
    redrawAll();
  };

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

    const canvasHeight = canvas.height;
    const convertedLines = lines.map(line => ({
      x1: line.x1,
      y1: canvasHeight - line.y1,
      x2: line.x2,
      y2: canvasHeight - line.y2
    }));

    const drawingData = {
      timestamp: new Date().toISOString(),
      originalLines: [...lines],
      convertedLines: convertedLines,
      misure: [...misure],
      angoli: [...angoli],
      vertici: [...vertici]
    };

	/*
	const blob = new Blob([JSON.stringify(drawingData, null, 2)], { type: "application/json" });
	const url = URL.createObjectURL(blob);
	const a = document.createElement("a");
	a.href = url;
	a.download = "disegno-before-submit.json";
	document.body.appendChild(a);
	a.click();
	document.body.removeChild(a);
	*/
	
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
	document.getElementById("disegnoJsonField").value = JSON.stringify(fullJson);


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



