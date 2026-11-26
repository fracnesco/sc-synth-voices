# sc-synth-voices

**Twelve pitched synth voices - acid, choir, collide, FM, lead, pad, pluck, reese, strings, sub, supersaw and sync - each with ten presets, for SuperDirt and Tidal or played on their own.** A SuperCollider extension.

```supercollider
SynthVoices.add(s);
SVPad.play((n: 3, note: 4, sustain: 2));      // the sweep pad, on e5, for two seconds
SVSupersaw.gui;                               // its window: display, macros, morph, vary, a keyboard
```

Each voice is a class built on [sc-synth-kit](https://github.com/fracnesco/sc-synth-kit): its SynthDef, its parameters
with their ranges, its presets. In Tidal they keep the names they have in
[SuperDirtGUI](https://github.com/fracnesco/superdirt-gui) - `sdgacid` ... `sdgsync` - and sound exactly as they did there:
every preset was rendered offline from the old files and from the classes, and they are sample-identical. The twelfth,
SVCollide (`sdgcollide`), was made here. On their own,
`note` (or `freq`) is the pitch with 0 on c5, a note lasts `sustain` seconds with its attack and release inside it, and it
is as loud as SuperDirt plays it at gain 1 (`amp` 1). `pan` goes 0 to 1.

| class | Tidal | what it is |
|---|---|---|
| SVAcid | sdgacid | a 303-like voice: one oscillator, a resonant low pass with an envelope |
| SVChoir | sdgchoir | three voices through the formants of a vowel, with breath |
| SVCollide | sdgcollide | modal synthesis: a mallet or a bow on two resonating objects (bar, marimba, string, membrane, plate, pipe, tube), side by side or one into the other |
| SVFM | sdgfm | two-operator FM: electric piano, bells, metal |
| SVLead | sdglead | a mono lead: two saws and a square, a filter, late vibrato |
| SVPad | sdgpad | a warm analog pad: drifting saws and pulses, a moving filter |
| SVPluck | sdgpluck | a plucked string (Karplus-Strong) |
| SVReese | sdgreese | the reese bass: detuned saws that beat, a sine under them |
| SVStrings | sdgstrings | a string machine: a saw an octave doubled, a chorus |
| SVSub | sdgsub | a sub bass: a sine with a quick drop and drive |
| SVSupersaw | sdgsupersaw | seven saws detuned the JP-8000 way |
| SVSync | sdgsync | a hard sync lead |

```supercollider
Pbind(\instrument, SVAcid.soloName, \dur, 0.125, \note, Pseq([-24, -24, -12, -24], inf), \sustain, 0.2).play;
SVFM.params;            // what each knob does, and its range
SVFM.presetNames;
```

## What it needs

[sc-synth-kit](https://github.com/fracnesco/sc-synth-kit) (the quark pulls it in). The windows need
[sc-fx-kit](https://github.com/fracnesco/sc-fx-kit); without it the voices play and there are no windows. Every voice
uses core SuperCollider UGens only; the choir's formants are its own table, collide's modes too.

A struck collide preset rings out: in SuperDirt the note lasts as long as the preset's ring (its `unitDuration`, 6 s for
the marimba) unless `sustain` or `legato` shortens it, and the synth frees itself once it is silent. On its own,
`SVCollide.play((n: 0))` takes the same length.

## Install

As a quark, hands-off:

```supercollider
Quarks.install("https://github.com/fracnesco/sc-synth-voices.git");
thisProcess.recompile;
```

Or, for a clone you edit, link sc-synth-kit first, then evaluate the first block of this repository's `install.scd`: it
links the folder as `SynthVoices`. Recompile. One or the other, not both: two copies on the class path is a duplicate class
error. `ln -s` is macOS and Linux; on Windows, use the quark.

SuperDirtGUI installs this quark itself and hands the voices to SuperDirt under their Tidal names.

## Check that it took

```supercollider
SynthVoices.voices;     // twelve classes
```

## Files

| file | what it is |
|---|---|
| `classes/SynthVoices.sc` | the twelve together: voices, names, add |
| `classes/SV*.sc` | one voice each: its SynthDef function, parameters and presets |
| `panels/*.scd` | what each voice's window shows |
| `install.scd` | link the clone into the extensions folder, check, unlink |
| `HelpSource/Classes/SynthVoices.schelp` | the help file |

## Issues

https://github.com/fracnesco/sc-synth-voices/issues

## License

MIT
