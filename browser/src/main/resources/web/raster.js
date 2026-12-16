/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */

/** Keeps the drawing buffer aligned with the visible board and screen density. */
class Raster {
    /** Encapsulates the browser and game canvas, for example new Raster(window, canvas).run(). */
    constructor(environment, canvas) {
        this.window = environment;
        this.canvas = canvas;
    }

    /** Resizes only when necessary and follows layout or monitor changes next frame. */
    run() {
        const bounds = this.canvas.getBoundingClientRect();
        const density = this.window.devicePixelRatio || 1;
        const width = Math.round(bounds.width * density);
        const height = Math.round(bounds.height * density);
        if (width > 0 && height > 0) {
            if (this.canvas.width !== width) this.canvas.setAttribute('width', width);
            if (this.canvas.height !== height) this.canvas.setAttribute('height', height);
        }
        this.window.requestAnimationFrame(() => this.run());
    }
}
window.addEventListener('load', () => new Raster(window, window.document.getElementById('board')).run());
