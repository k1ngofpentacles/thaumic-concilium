"""C4c part 4: the Tally Knot's four cue sounds, generated (original, no sampled audio). Mono, 44.1 kHz, Ogg Vorbis, about one
second each, quiet (peaks near -10 dBFS). Needs numpy and soundfile, so run with plain python from the module root:
    python tools/gen_c4c_knot_sounds.py
The ogg files are committed; gen_all.py does not run this.
  knot_answer  a soft rising glassy tone (two partials a fifth apart, sliding up, bell-like decay)
  knot_thin    a gutter: a falling breathy tone that dies (band-passed noise riding a falling sine)
  knot_cult    a taut thread drawn tight: a low creak with a slight pull (pulsing saw, pitch creeping up, rasp)
  knot_empty   a wooden bead sliding down a thread, then a soft hollow knock at the bottom; no tone of light
"""
import os
import numpy as np
import soundfile as sf

SR = 44100
OUT = os.path.join('src', 'main', 'resources', 'assets', 'thaumicconcilium', 'sounds')
rng = np.random.default_rng(41)


def tt(sec):
    return np.arange(int(SR * sec)) / SR


def bandpass(x, lo, hi):
    spec = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    spec[(f < lo) | (f > hi)] = 0
    return np.fft.irfft(spec, len(x))


def env(t, attack, decay):
    return np.minimum(1.0, t / attack) * np.exp(-t / decay)


def sweep(t, f0, f1, dur):
    """A sine whose frequency glides f0 -> f1 over `dur` seconds (then holds)."""
    f = f0 + (f1 - f0) * np.clip(t / dur, 0, 1)
    return np.sin(2 * np.pi * np.cumsum(f) / SR)


def finish(name, x, peak=0.32):
    x = x / np.max(np.abs(x)) * peak
    n = int(SR * 0.04)
    x[-n:] *= np.linspace(1, 0, n)             # no click at the end
    path = os.path.join(OUT, name + '.ogg')
    os.makedirs(OUT, exist_ok=True)
    sf.write(path, x.astype('float32'), SR, format='OGG', subtype='VORBIS')
    print('wrote', path)


# answered: rising glassy
t = tt(1.0)
x = (sweep(t, 620, 930, 0.45) + 0.45 * sweep(t, 930, 1395, 0.45) + 0.18 * sweep(t, 1860, 2790, 0.45)) * env(t, 0.03, 0.34)
finish('knot_answer', x)

# thin land: a gutter, falling, breathy
t = tt(1.0)
tone = sweep(t, 560, 190, 0.8)
breath = bandpass(rng.normal(size=len(t)), 700, 2600)
breath /= np.max(np.abs(breath))
x = (0.8 * tone + 0.55 * breath * (0.5 + 0.5 * np.sin(2 * np.pi * 9 * t))) * env(t, 0.02, 0.28)
finish('knot_thin', x)

# cult near: a thread drawn tight, a low creak with a slight pull
t = tt(1.0)
f = 78 + 22 * np.clip(t / 0.9, 0, 1) ** 2 + 4 * np.sin(2 * np.pi * 13 * t)
phase = 2 * np.pi * np.cumsum(f) / SR
saw = sum(np.sin(k * phase) / k for k in range(1, 9))
rasp = bandpass(rng.normal(size=len(t)), 400, 3200)
rasp /= np.max(np.abs(rasp))
creak = 0.55 + 0.45 * np.sin(2 * np.pi * (11 + 9 * t) * t) ** 2
x = (saw * 0.35 + 1.0 * rasp * creak) * np.minimum(1.0, t / 0.06) * np.exp(-np.clip(t - 0.55, 0, None) / 0.2)
finish('knot_cult', x)

# nothing to give: a bead slides down a thread (a thin rasp that slows), then a soft hollow knock; no tone of light
t = tt(1.0)
slide_end = 0.55
rub = bandpass(rng.normal(size=len(t)), 1800, 5200)
rub /= np.max(np.abs(rub))
stutter = 0.6 + 0.4 * np.sin(2 * np.pi * (34 - 24 * np.clip(t / slide_end, 0, 1)) * t)
slide = rub * stutter * np.minimum(1.0, t / 0.015) * (t < slide_end) * (1 - 0.4 * np.clip(t / slide_end, 0, 1))
tk = np.clip(t - 0.6, 0, None)
knock = (np.sin(2 * np.pi * 168 * tk) + 0.5 * np.sin(2 * np.pi * 331 * tk)) * np.exp(-tk / 0.05) * (t >= 0.6)
click = bandpass(rng.normal(size=len(t)), 500, 2500) * np.exp(-tk / 0.006) * (t >= 0.6)
x = 0.38 * slide + 0.9 * knock + 0.5 * click / (np.max(np.abs(click)) + 1e-9)
finish('knot_empty', x)
