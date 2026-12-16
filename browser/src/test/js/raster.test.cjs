/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

/** Creates a canvas whose CSS size and pixel density can change independently. */
function fixture(width, density) {
    const frames = [];
    const canvas = {
        width: 640, height: 640, writes: 0, bounds: {width, height: width},
        /** Measures the visible drawing area. */
        getBoundingClientRect() { return this.bounds; },
        /** Resizes the drawing buffer. */
        setAttribute(name, value) { this[name] = Number(value); this.writes++; }
    };
    const window = Object.assign(new EventTarget(), {
        devicePixelRatio: density,
        document: {getElementById() { return canvas; }},
        /** Queues one frame without starting an unbounded loop. */
        requestAnimationFrame(action) { frames.push(action); }
    });
    vm.runInNewContext(
        fs.readFileSync(path.join(__dirname, '../../main/resources/web/raster.js'), 'utf8'), {window}
    );
    window.dispatchEvent(new Event('load'));
    return {window, canvas, frames};
}

/** Reproduces undersized drawing buffers on dense screens. */
test('Retina rendering uses physical pixels instead of a fixed buffer', {timeout: 1000}, () => {
    const {canvas} = fixture(357.5, 3);
    assert.deepEqual([canvas.width, canvas.height], [1073, 1073], 'The drawing buffer ignored screen density');
});

/** Tracks responsive layout without changing the logical game grid. */
test('Resizing the board updates its physical resolution', {timeout: 1000}, () => {
    const {canvas, frames} = fixture(557, 2);
    canvas.bounds = {width: 341, height: 341};
    frames.shift()();
    assert.deepEqual([canvas.width, canvas.height], [682, 682], 'A resized board kept its old resolution');
});

/** Covers moving the window between monitors without a CSS resize. */
test('A density change refreshes the drawing buffer', {timeout: 1000}, () => {
    const {window, canvas, frames} = fixture(411, 1);
    window.devicePixelRatio = 2.5;
    frames.shift()();
    assert.equal(canvas.width, 1028, 'A monitor change kept the old pixel density');
});

/** Avoids clearing the GPU buffer when dimensions have not changed. */
test('An unchanged frame does not reset the drawing buffer', {timeout: 1000}, () => {
    const {canvas, frames} = fixture(373, 2);
    canvas.writes = 0;
    frames.shift()();
    assert.equal(canvas.writes, 0, 'An unchanged frame reset the drawing buffer');
});

/** Keeps hidden or transient zero-size canvases usable. */
test('A hidden board does not allocate an empty drawing buffer', {timeout: 1000}, () => {
    const {canvas} = fixture(0, 2);
    assert.deepEqual([canvas.width, canvas.height], [640, 640], 'A hidden board discarded its drawing buffer');
});
