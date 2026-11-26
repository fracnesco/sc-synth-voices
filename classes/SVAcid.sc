// SVAcid - a 303-like voice: one oscillator, a resonant low pass, and an envelope that opens the filter on each note.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgacid;
// on its own it plays as SVAcid.play, or Pbind(\instrument, SVAcid.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgacid.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVAcid : SynthVoice {
	*voiceName { ^\sdgacid }
	*isDrum { ^false }

	*description {
		^"a 303-like voice: one oscillator, a resonant low pass, and an envelope that opens the filter on each note. plucks and arpeggios too."
	}

	*params {
		^[
			(name: \sdgcut, range: "30 to 18000 Hz", text: "the filter with its envelope closed"),
			(name: \sdgq, range: "0 to 1", text: "resonance; near 1 it squelches"),
			(name: \sdgenv, range: "0 to 1", text: "how far each note opens the filter (6 octaves at 1)"),
			(name: \sdgdecay, range: "0.01 to 2 s", text: "how fast it closes again"),
			(name: \sdgaccent, range: "0 to 1", text: "louder, brighter and shorter, the 303's accent"),
			(name: \sdgslide, range: "-24 to 24 semitones", text: "a note starts this far away and glides home"),
			(name: \sdgglide, range: "0.01 to 1 s", text: "how long that glide takes"),
			(name: \sdgwave, range: "0 to 1", text: "0 a saw, 1 a square"),
			(name: \sdgkey, range: "0 to 1", text: "keytrack: 1 moves the cutoff an octave per octave around c5"),
			(name: \sdgcurve, range: "-8 to 8", text: "the filter envelope's bend: -4 as made, 0 straight"),
			(name: \sdgdrive, range: "0 to 1", text: "saturation after the filter: 0.5 as made, 0 clean, 1 hard")
		]
	}

	*presets {
		^[
			(presetName: "303"),	// 0 303: the def's defaults
			(presetName: "squelch", sdgcut: 200, sdgq: 0.85, sdgenv: 0.85, sdgdecay: 0.25),	// 1 squelch
			(presetName: "square", sdgcut: 350, sdgq: 0.7, sdgenv: 0.6, sdgdecay: 0.2, sdgwave: 1),	// 2 square
			(presetName: "deep rubber", sdgcut: 120, sdgq: 0.3, sdgenv: 0.35, sdgdecay: 0.3),	// 3 deep rubber
			(presetName: "plucky", sdgcut: 500, sdgq: 0.4, sdgenv: 0.7, sdgdecay: 0.06, sdgaccent: 0.2),	// 4 plucky
			(presetName: "screamer", sdgcut: 400, sdgq: 0.85, sdgenv: 1, sdgdecay: 0.4, sdgaccent: 0.4),	// 5 screamer
			(presetName: "open", sdgcut: 2500, sdgq: 0.5, sdgenv: 0.3, sdgdecay: 0.5, sdgwave: 0.5),	// 6 open
			(presetName: "muted", sdgcut: 180, sdgq: 0.2, sdgenv: 0.2, sdgdecay: 0.1, sdgwave: 0.3),	// 7 muted
			(presetName: "long decay", sdgcut: 250, sdgq: 0.8, sdgenv: 0.75, sdgdecay: 1.2),	// 8 long decay
			(presetName: "slow glide", sdgcut: 600, sdgq: 0.6, sdgenv: 0.5, sdgdecay: 0.3, sdgglide: 0.25, sdgwave: 0.2)	// 9 slow glide
		]
	}

	*graph { |output|

		^{ |out, sustain = 0.2, pan = 0.5, freq = 110, accelerate = 0,
			sdgcut = 300, sdgq = 0.6, sdgenv = 0.6, sdgdecay = 0.15, sdgaccent = 0,
			sdgslide = 0, sdgglide = 0.06, sdgwave = 0, sdgkey = 0, sdgcurve = -4, sdgdrive = 0.5|
			var env = EnvGen.ar(Env([0, 1, 1, 0], [0.002, (sustain - 0.012).max(0.001), 0.01]), doneAction: 2);
			var sweep = EnvGen.ar(Env.perc(0.001, sdgdecay * (1 - (sdgaccent * 0.5)), 1, sdgcurve.clip(-8, 8)));
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain) * XLine.kr(sdgslide.midiratio, 1, sdgglide);
			// keytrack: 1 moves the cutoff an octave per octave around c5; 0, as before, not at all
			var cutoff = sdgcut * (2 ** ((sdgenv + (sdgaccent * 0.4)) * 6 * sweep)) * ((pitch / 261.6256) ** sdgkey.clip(0, 1));
			var sig = XFade2.ar(Saw.ar(pitch), Pulse.ar(pitch), sdgwave * 2 - 1);
			sig = MoogFF.ar(sig, cutoff.clip(30, 18000), sdgq.clip(0, 1) * 3.6);
			// drive: 0.5 is the saturation it always had, 0 none (the same small-signal level),
			// above 0.5 up to four times as hard, its level kept
			sig = {
				var g = 1.5 + sdgq + sdgaccent, d = sdgdrive.clip(0, 1), wet = (d / 0.5).min(1), k = g * (1 + ((d - 0.5).max(0) / 0.5 * 3));
				var clean = sig * g;
				(clean + ((((sig * k).tanh * (g / k)) - clean) * wet)) * (1.65 + (sdgaccent * 0.9))
			}.value;
			output.(out, sig, pan, env);
		}
	}
}
