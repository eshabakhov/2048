/*
 * SPDX-FileCopyrightText: 2026 Eset
 * SPDX-License-Identifier: MIT
 */

/** Connects game lifecycle events to the Yandex Games SDK. */
class Platform {
    /** Encapsulates the browser and initializes lifecycle state. */
    constructor(environment) {
        this.window = environment;
        this.sdk = {};
        this.state = {resources: false, reported: false, playing: false, started: false, failed: false};
        this.reasons = new Set(['loading']);
    }

    /** Subscribes to browser and Java game events. */
    listen() {
        const document = this.window.document;
        this.translate(this.window.navigator.language);
        this.window.addEventListener('message', event => {
            if (event.source === this.window && event.origin === this.window.location.origin) {
                if (event.data === '2048:game-ready') this.ready();
                else if (event.data === '2048:game-phase') this.phase();
            }
        });
        document.addEventListener('visibilitychange', () => {
            if (document.hidden) this.pause('hidden');
            else this.resume('hidden');
        });
        this.window.addEventListener('blur', () => this.pause('focus'));
        this.window.addEventListener('focus', () => this.resume('focus'));
        this.window.addEventListener('pagehide', () => this.pause('page'));
        this.window.addEventListener('pageshow', () => this.resume('page'));
        document.getElementById('retry').addEventListener('click', () => this.boot());
        if (document.hidden) this.reasons.add('hidden');
        this.sync();
    }

    /** Starts the game once or offers recovery after initialization fails. */
    boot() {
        if (this.state.started) {
            if (this.state.failed) this.window.location.reload();
            return Promise.resolve(true);
        }
        if (this.state.pending) return this.state.pending;
        this.state.failed = false;
        this.reasons.delete('error');
        this.reasons.add('loading');
        this.window.document.getElementById('retry').hidden = true;
        this.sync();
        this.state.pending = this.run().then(() => {
            this.state.started = true;
            this.window.main([]);
            return true;
        }).catch(() => {
            this.fail();
            return false;
        }).finally(() => { delete this.state.pending; });
        return this.state.pending;
    }

    /** Initializes the official SDK before starting Java. */
    async run() {
        if (!this.window.YaGames && this.local()) return;
        if (!this.window.YaGames) await this.load();
        const sdk = await this.wait(this.window.YaGames.init());
        if (typeof sdk?.features?.LoadingAPI?.ready !== 'function' ||
            typeof sdk?.features?.GameplayAPI?.start !== 'function' ||
            typeof sdk?.features?.GameplayAPI?.stop !== 'function' || typeof sdk?.on !== 'function') {
            throw new Error('SDK initialization returned an incomplete API');
        }
        this.sdk = sdk;
        sdk.on('game_api_pause', () => this.pause('platform'));
        sdk.on('game_api_resume', () => this.resume('platform'));
        this.translate(sdk.environment?.i18n?.lang || 'en');
    }

    /** Recognizes static development servers on loopback and private networks. */
    local() {
        const host = this.window.location.hostname;
        return host === 'localhost' || host === '[::1]' || host.endsWith('.localhost') ||
            /^(?:(?:127|10)\.\d+\.\d+\.\d+|192\.168\.\d+\.\d+|172\.(?:1[6-9]|2\d|3[01])\.\d+\.\d+)$/.test(host) || host === '0.0.0.0';
    }

    /** Loads the SDK from the root provided by Yandex Games. */
    async load() {
        const script = this.window.document.createElement('script');
        script.src = '/sdk.js';
        script.async = true;
        try {
            await this.wait(new Promise((resolve, reject) => {
                script.onload = resolve;
                script.onerror = () => reject(new Error('SDK script failed to load'));
                this.window.document.head.append(script);
            }));
        } catch (error) {
            script.remove?.();
            throw error;
        }
    }

    /** Limits SDK loading and initialization to twelve seconds. */
    async wait(operation) {
        let timer;
        try {
            return await Promise.race([operation, new Promise((resolve, reject) => {
                timer = this.window.setTimeout(() => reject(new Error('SDK initialization timed out')), 12000);
            })]);
        } finally {
            this.window.clearTimeout(timer);
        }
    }

    /** Marks completion of the first frame after resources and controls are ready. */
    ready() {
        if (!this.state.resources) {
            this.state.resources = true;
            this.reasons.delete('loading');
            this.sync();
        }
    }

    /** Stops gameplay while retaining other outstanding pause causes. */
    pause(reason) {
        this.reasons.add(reason);
        this.sync();
    }

    /** Releases one pause cause without overriding other pauses or menus. */
    resume(reason) {
        this.reasons.delete(reason);
        this.sync();
    }

    /** Keeps victory and game-over panels outside gameplay markup. */
    phase() {
        const phase = this.window.document.body.getAttribute('data-phase');
        if (!phase || phase === 'ACTIVE') this.reasons.delete('result');
        else this.reasons.add('result');
        this.sync();
    }

    /** Applies input blocking and emits deduplicated readiness and gameplay calls. */
    sync() {
        const document = this.window.document;
        const blocked = [...this.reasons].some(reason => reason !== 'result');
        const previous = document.body.hasAttribute('data-paused');
        document.body.toggleAttribute('data-paused', blocked);
        document.getElementById('game').toggleAttribute('inert', blocked || this.reasons.has('result'));
        document.querySelectorAll('button').forEach(button => { button.disabled = blocked && button.id !== 'retry'; });
        document.getElementById('connection').hidden = !blocked;
        if (!this.state.failed) {
            document.getElementById('connection-text').textContent = this.state.resources ? this.state.words.paused : this.state.words.loading;
        }
        try {
            if (this.state.resources && !blocked && !this.state.reported) {
                this.state.reported = true;
                this.sdk.features?.LoadingAPI?.ready();
            }
            const playing = this.state.reported && this.reasons.size === 0;
            if (playing !== this.state.playing) {
                this.state.playing = playing;
                if (playing) this.sdk.features?.GameplayAPI?.start();
                else this.sdk.features?.GameplayAPI?.stop();
            }
        } catch (error) {
            this.fail();
            return;
        }
        if (previous !== blocked) document.dispatchEvent(new Event(blocked ? 'game-pause' : 'game-resume'));
    }

    /** Shows a recoverable connection error while gameplay remains blocked. */
    fail() {
        const document = this.window.document;
        const previous = document.body.hasAttribute('data-paused');
        this.state.failed = true;
        this.state.playing = false;
        this.reasons.add('error');
        document.body.setAttribute('data-paused', '');
        document.getElementById('game').setAttribute('inert', '');
        document.querySelectorAll('button').forEach(button => { button.disabled = button.id !== 'retry'; });
        document.getElementById('connection').hidden = false;
        document.getElementById('connection-text').textContent = this.state.words.failure;
        document.getElementById('retry').hidden = false;
        if (!previous) document.dispatchEvent(new Event('game-pause'));
    }

    /** Selects supported interface text from the SDK language with English fallback. */
    translate(language) {
        const code = String(language || 'en').toLowerCase().split('-')[0] === 'ru' ? 'ru' : 'en';
        const words = {
            en: {
                intro: 'Join the numbers. Reach 2048.', 'score-label': 'Score', 'best-label': 'Best',
                restart: 'New game', again: 'New game', continue: 'Continue playing',
                hint: 'Use arrow keys or WASD. Swipe on touchscreens.', retry: 'Try again',
                won: 'You reached 2048!', lost: 'Game over', final: 'Score %s', board: '2048 game board',
                loading: 'Loading game…', paused: 'Game paused',
                failure: 'Could not connect to Yandex Games. Please try again.'
            },
            ru: {
                intro: 'Объединяйте числа. Дойдите до 2048.', 'score-label': 'Счёт', 'best-label': 'Рекорд',
                restart: 'Новая игра', again: 'Новая игра', continue: 'Продолжить игру',
                hint: 'Используйте стрелки или WASD. На телефоне — свайпы.', retry: 'Повторить',
                won: 'Вы достигли 2048!', lost: 'Игра окончена', final: 'Счёт %s', board: 'Игровое поле 2048',
                loading: 'Загрузка игры…', paused: 'Игра приостановлена',
                failure: 'Не удалось подключиться к Яндекс Играм. Попробуйте ещё раз.'
            }
        }[code];
        this.state.words = words;
        this.window.document.documentElement.lang = code;
        for (const id of ['intro', 'score-label', 'best-label', 'restart', 'again', 'continue', 'hint', 'retry']) {
            this.window.document.getElementById(id).textContent = words[id];
        }
        for (const id of ['won', 'lost', 'final']) {
            this.window.document.body.setAttribute('data-' + id, words[id]);
        }
        this.window.document.getElementById('board').setAttribute('aria-label', words.board);
    }
}
window.platform = new Platform(window);
window.platform.listen();
window.addEventListener('load', () => window.platform.boot());
