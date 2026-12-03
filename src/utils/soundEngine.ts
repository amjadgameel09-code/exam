/**
 * Miqyas Offline Audio Synthesizer (Web Audio API — Zero External Audio Files)
 * Synthesizes three refined studio-like UI chimes using warm sine/triangle harmonics
 * and smooth ADSR envelopes:
 *  1. playExamComplete — uplifting harmonic arpeggio chord (C5 -> E5 -> G5 -> C6)
 *  2. playTimerEnd     — clear, dignified triple soft-bell chime
 *  3. playStepNext     — subtle, crisp UI step-advance tick
 */

const SOUND_STORAGE_KEY = 'miqyas_sound_enabled';

interface ToneSpec {
  freqHz: number;
  startOffsetSec: number;
  durationSec: number;
  volume: number;
}

class MiqyasSoundEngine {
  private ctx: AudioContext | null = null;
  private enabled: boolean = this.loadPersistedEnabled();

  private loadPersistedEnabled(): boolean {
    try {
      if (typeof window === 'undefined' || !window.localStorage) return true;
      const raw = window.localStorage.getItem(SOUND_STORAGE_KEY);
      return raw === null ? true : raw === 'true';
    } catch {
      return true;
    }
  }

  public isSoundEnabled(): boolean {
    return this.enabled;
  }

  public setSoundEnabled(value: boolean): void {
    this.enabled = value;
    try {
      if (typeof window !== 'undefined' && window.localStorage) {
        window.localStorage.setItem(SOUND_STORAGE_KEY, String(value));
      }
    } catch {
      // Ignore storage quota / private-mode errors
    }
  }

  public toggleSound(): boolean {
    const next = !this.enabled;
    this.setSoundEnabled(next);
    if (next) {
      this.unlockAudio();
      this.playStepNext(true);
    }
    return next;
  }

  private getOrCreateContext(): AudioContext | null {
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx =
        window.AudioContext ||
        (window as unknown as { webkitAudioContext?: typeof AudioContext })
          .webkitAudioContext;
      if (!AudioCtx) return null;
      this.ctx = new AudioCtx();
    }
    return this.ctx;
  }

  /**
   * Call on the first user gesture (e.g., tapping "ابدأ الاختبار") so mobile browsers
   * and Android WebView reliably unlock and resume the AudioContext.
   */
  public unlockAudio(): void {
    const ctx = this.getOrCreateContext();
    if (!ctx) return;
    if (ctx.state === 'suspended') {
      void ctx.resume().catch(() => {});
    }
  }

  /**
   * 1. Exam Completion Chime:
   * Serene harmonic marimba/bell arpeggio (C5 -> E5 -> G5 -> C6) with gentle decay.
   */
  public playExamComplete(forcePreview = false): void {
    if (!this.enabled && !forcePreview) return;
    const notes: ToneSpec[] = [
      { freqHz: 523.25, startOffsetSec: 0.0, durationSec: 0.72, volume: 0.24 }, // C5
      { freqHz: 659.25, startOffsetSec: 0.11, durationSec: 0.75, volume: 0.24 }, // E5
      { freqHz: 783.99, startOffsetSec: 0.22, durationSec: 0.80, volume: 0.26 }, // G5
      { freqHz: 1046.5, startOffsetSec: 0.34, durationSec: 1.1, volume: 0.28 }, // C6
    ];
    this.scheduleChime(notes);
  }

  /**
   * 2. Timer Finished Alert:
   * Clear, dignified triple soft-bell chime when the countdown hits 00:00.
   */
  public playTimerEnd(forcePreview = false): void {
    if (!this.enabled && !forcePreview) return;
    const notes: ToneSpec[] = [
      // Chime 1 (warm fifth resonance)
      { freqHz: 659.25, startOffsetSec: 0.0, durationSec: 0.42, volume: 0.18 },
      { freqHz: 880.0, startOffsetSec: 0.0, durationSec: 0.50, volume: 0.26 },
      // Chime 2
      { freqHz: 659.25, startOffsetSec: 0.38, durationSec: 0.42, volume: 0.18 },
      { freqHz: 880.0, startOffsetSec: 0.38, durationSec: 0.50, volume: 0.26 },
      // Chime 3 (serene resolve)
      { freqHz: 659.25, startOffsetSec: 0.76, durationSec: 0.65, volume: 0.18 },
      { freqHz: 880.0, startOffsetSec: 0.76, durationSec: 0.85, volume: 0.28 },
    ];
    this.scheduleChime(notes);
  }

  /**
   * 3. Step Advance Soft Tick:
   * Subtle, crisp modern UI harmonic chime when moving to the next question.
   */
  public playStepNext(forcePreview = false): void {
    if (!this.enabled && !forcePreview) return;
    const notes: ToneSpec[] = [
      { freqHz: 783.99, startOffsetSec: 0.0, durationSec: 0.09, volume: 0.14 },
      { freqHz: 1046.5, startOffsetSec: 0.03, durationSec: 0.12, volume: 0.12 },
    ];
    this.scheduleChime(notes);
  }

  private scheduleChime(tones: ToneSpec[]): void {
    const ctx = this.getOrCreateContext();
    if (!ctx) return;

    const trigger = () => {
      const baseTime = ctx.currentTime + 0.01;

      for (const tone of tones) {
        const start = baseTime + tone.startOffsetSec;
        const end = start + tone.durationSec;

        // Warm fundamental sine oscillator
        const fundamental = ctx.createOscillator();
        fundamental.type = 'sine';
        fundamental.frequency.setValueAtTime(tone.freqHz, start);

        // Soft triangle 2nd harmonic for acoustic bell/marimba warmth
        const overtone = ctx.createOscillator();
        overtone.type = 'triangle';
        overtone.frequency.setValueAtTime(tone.freqHz * 2, start);

        const overtoneGain = ctx.createGain();
        overtoneGain.gain.setValueAtTime(0.18, start);
        overtoneGain.gain.exponentialRampToValueAtTime(0.001, start + tone.durationSec * 0.65);

        // Master ADSR gain envelope (soft 12ms attack -> exponential bell release)
        const envelope = ctx.createGain();
        envelope.gain.setValueAtTime(0.0001, start);
        envelope.gain.linearRampToValueAtTime(tone.volume, start + 0.012);
        envelope.gain.exponentialRampToValueAtTime(0.0001, end);

        fundamental.connect(envelope);
        overtone.connect(overtoneGain);
        overtoneGain.connect(envelope);
        envelope.connect(ctx.destination);

        fundamental.start(start);
        overtone.start(start);
        fundamental.stop(end + 0.02);
        overtone.stop(end + 0.02);
      }
    };

    if (ctx.state === 'suspended') {
      void ctx.resume().then(trigger).catch(() => {});
    } else {
      trigger();
    }
  }
}

export const soundEngine = new MiqyasSoundEngine();

export const unlockAudio = (): void => soundEngine.unlockAudio();
export const playExamComplete = (forcePreview = false): void =>
  soundEngine.playExamComplete(forcePreview);
export const playTimerEnd = (forcePreview = false): void =>
  soundEngine.playTimerEnd(forcePreview);
export const playStepNext = (forcePreview = false): void =>
  soundEngine.playStepNext(forcePreview);
export const isSoundEnabled = (): boolean => soundEngine.isSoundEnabled();
export const setSoundEnabled = (enabled: boolean): void =>
  soundEngine.setSoundEnabled(enabled);
export const toggleSound = (): boolean => soundEngine.toggleSound();
