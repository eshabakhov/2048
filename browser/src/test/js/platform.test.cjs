/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');

/** Creates an isolated DOM element for the platform boundary. */
function element(id) {
    const attributes = new Map();
    return Object.assign(new EventTarget(), {
        id, hidden: false, disabled: false, textContent: '',
        /** Reads an attribute. */
        getAttribute(name) { return attributes.get(name); },
        /** Stores an attribute. */
        setAttribute(name, value) { attributes.set(name, value); },
        /** Removes an attribute. */
        removeAttribute(name) { attributes.delete(name); },
        /** Checks an attribute. */
        hasAttribute(name) { return attributes.has(name); },
        /** Toggles an attribute. */
        toggleAttribute(name, enabled) {
            if (enabled) attributes.set(name, '');
            else attributes.delete(name);
        }
    });
}

/** Creates a fresh SDK and browser without network access. */
function fixture(options = {}) {
    const calls = [];
    const events = new Map();
    const requests = [];
    const sdk = {
        environment: {i18n: {lang: options.language || 'en'}},
        features: {
            LoadingAPI: {ready() { calls.push('ready'); }},
            GameplayAPI: {
                start() { calls.push('start'); },
                stop() { calls.push('stop'); }
            }
        },
        on(name, callback) { events.set(name, callback); }
    };
    const elements = new Map();
    for (const id of ['game', 'board', 'result', 'connection', 'connection-text', 'retry',
        'intro', 'score-label', 'best-label', 'restart', 'hint', 'continue', 'again']) {
        elements.set(id, element(id));
    }
    const document = Object.assign(new EventTarget(), {
        body: element('body'), documentElement: element('html'), hidden: false,
        getElementById(id) { return elements.get(id); },
        querySelectorAll() {
            return ['restart', 'continue', 'again', 'retry'].map(id => elements.get(id));
        },
        createElement() { return element('script'); }
    });
    const window = Object.assign(new EventTarget(), {
        document, navigator: {language: options.browser || 'en'},
        location: {origin: 'https://platform.example', hostname: options.host || 'platform.example', reload() { calls.push('reload'); }},
        setTimeout(callback, delay) { return setTimeout(callback, Math.min(delay, 30)); },
        clearTimeout,
        main() { calls.push('main'); }
    });
    document.head = {
        append(script) {
            requests.push(script.src);
            window.YaGames = {init: async () => sdk};
            queueMicrotask(() => script.onload());
        }
    };
    if (!options.load) window.YaGames = {init: options.init || (async () => sdk)};
    const source = fs.readFileSync(path.join(__dirname, '../../main/resources/web/platform.js'), 'utf8');
    vm.runInNewContext(source, {window, Event, console}, {filename: 'platform.js'});
    return {window, document, elements, calls, events, sdk, requests, platform: window.platform};
}

/** Sends a lifecycle notification through the same window boundary as Java. */
function signal(context, name) {
    context.window.dispatchEvent(Object.assign(new Event('message'), {
        source: context.window, origin: context.window.location.origin, data: '2048:' + name
    }));
}

/** Requires the real first-frame event before reporting readiness. */
test('Readiness is reported once after the first interactive frame', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    signal(context, 'game-ready');
    signal(context, 'game-ready');
    assert.deepEqual(context.calls, ['main', 'ready', 'start'], 'Readiness was early or duplicated');
});

/** Exercises official script loading before SDK initialization. */
test('The SDK is loaded from the platform root before initialization', {timeout: 1000}, async () => {
    const context = fixture({load: true});
    await context.platform.boot();
    assert.deepEqual(context.requests, ['/sdk.js'], 'The SDK used an incorrect script URL');
});

/** Checks SDK language precedence over browser language. */
test('The SDK language selects the Russian interface', {timeout: 1000}, async () => {
    const context = fixture({language: 'ru', browser: 'en'});
    await context.platform.boot();
    assert.equal(context.elements.get('restart').textContent, 'Новая игра', 'The SDK language was ignored');
});

/** Keeps unsupported language selection predictable. */
test('An unsupported SDK language uses English', {timeout: 1000}, async () => {
    const context = fixture({language: 'tr', browser: 'ru'});
    await context.platform.boot();
    assert.equal(context.document.documentElement.lang, 'en', 'The fallback language was incorrect');
});

/** Keeps localhost usable without SDK network requests. */
test('A local static server starts without the SDK', {timeout: 1000}, async () => {
    const context = fixture({host: 'localhost', load: true});
    await context.platform.boot();
    signal(context, 'game-ready');
    assert.deepEqual([context.requests, context.calls], [[], ['main']], 'Local startup required the SDK');
});

/** Preserves nested pause causes while the platform resumes. */
test('Resuming the platform keeps hidden gameplay paused', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    signal(context, 'game-ready');
    context.events.get('game_api_pause')();
    context.document.hidden = true;
    context.document.dispatchEvent(new Event('visibilitychange'));
    context.events.get('game_api_resume')();
    assert.deepEqual(context.calls, ['main', 'ready', 'start', 'stop'], 'A hidden page resumed gameplay');
});

/** Restores interaction after every external pause cause is released. */
test('Platform pause blocks input and resume reopens it', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    signal(context, 'game-ready');
    context.events.get('game_api_pause')();
    const paused = context.document.body.hasAttribute('data-paused');
    context.events.get('game_api_resume')();
    assert.deepEqual(
        [paused, context.document.body.hasAttribute('data-paused'), context.calls],
        [true, false, ['main', 'ready', 'start', 'stop', 'start']], 'Platform pause was not respected'
    );
});

/** Keeps outcome panels outside active gameplay markup. */
test('A platform resume leaves the victory panel stopped', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    signal(context, 'game-ready');
    context.document.body.setAttribute('data-phase', 'WON');
    signal(context, 'game-phase');
    context.events.get('game_api_pause')();
    context.events.get('game_api_resume')();
    assert.deepEqual(context.calls, ['main', 'ready', 'start', 'stop'], 'The victory panel resumed gameplay');
});

/** Reports the next gameplay segment only when the panel closes. */
test('Continuing from the victory panel starts gameplay again', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    signal(context, 'game-ready');
    context.document.body.setAttribute('data-phase', 'LOST');
    signal(context, 'game-phase');
    context.document.body.setAttribute('data-phase', 'ACTIVE');
    signal(context, 'game-phase');
    assert.deepEqual(context.calls, ['main', 'ready', 'start', 'stop', 'start'], 'Closing a panel left gameplay stopped');
});

/** Shows an actionable failure without starting the game. */
test('SDK initialization failure blocks startup and offers retry', {timeout: 1000}, async () => {
    const context = fixture({init: async () => { throw new Error('SDK unavailable'); }});
    await context.platform.boot();
    assert.deepEqual(
        [context.calls, context.elements.get('connection').hidden, context.elements.get('retry').hidden],
        [[], false, false], 'SDK initialization failure did not offer recovery'
    );
});

/** Recovers from a transient initialization failure once. */
test('Retry starts the game once after SDK recovery', {timeout: 1000}, async () => {
    const context = fixture({init: async () => { throw new Error('SDK unavailable'); }});
    await context.platform.boot();
    context.window.YaGames.init = async () => context.sdk;
    await context.platform.boot();
    await context.platform.boot();
    assert.deepEqual(context.calls, ['main'], 'Retry duplicated game initialization');
});

/** Bounds the wait for an SDK that never initializes. */
test('An initialization timeout leaves a retryable error', {timeout: 1000}, async () => {
    const context = fixture({init: () => new Promise(() => {})});
    await context.platform.boot();
    assert.equal(context.elements.get('retry').hidden, false, 'SDK initialization waited indefinitely');
});

/** Receives lifecycle notifications from the compiled Java window. */
test('Java lifecycle messages report readiness', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    context.window.dispatchEvent(Object.assign(new Event('message'), {
        source: context.window, origin: context.window.location.origin, data: '2048:game-ready'
    }));
    assert.deepEqual(context.calls, ['main', 'ready', 'start'], 'Java readiness was lost');
});

/** Rejects messages belonging to unrelated frames and origins. */
test('Foreign lifecycle messages cannot unlock the game', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    for (const [source, origin] of [[{}, context.window.location.origin], [context.window, 'https://чужой.example']]) {
        context.window.dispatchEvent(Object.assign(new Event('message'), {source, origin, data: '2048:game-ready'}));
    }
    assert.deepEqual(context.calls, ['main'], 'A foreign frame unlocked gameplay');
});

/** Defers readiness while startup advertising prevents interaction. */
test('Startup pause delays readiness until the screen becomes interactive', {timeout: 1000}, async () => {
    const context = fixture();
    await context.platform.boot();
    context.events.get('game_api_pause')();
    signal(context, 'game-ready');
    const before = [...context.calls];
    context.events.get('game_api_resume')();
    assert.deepEqual([before, context.calls], [['main'], ['main', 'ready', 'start']], 'Startup pause reported readiness too early');
});

/** Keeps script download errors recoverable. */
test('SDK script failure offers retry without starting Java', {timeout: 1000}, async () => {
    const context = fixture({load: true});
    context.document.head.append = script => queueMicrotask(() => script.onerror());
    await context.platform.boot();
    assert.deepEqual([context.calls, context.elements.get('retry').hidden], [[], false], 'Script failure left startup unresolved');
});

/** Rejects an SDK response without the required lifecycle interface. */
test('An incomplete SDK cannot start the game', {timeout: 1000}, async () => {
    const context = fixture({init: async () => ({environment: {i18n: {lang: 'ru'}}})});
    await context.platform.boot();
    assert.deepEqual([context.calls, context.document.body.hasAttribute('data-paused')], [[], true], 'An incomplete SDK allowed gameplay');
});
