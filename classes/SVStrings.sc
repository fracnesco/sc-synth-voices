// SVStrings - a string machine: one bright saw an octave doubled, thickened by a chorus of three modulated delays, the sound of the Solina.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgstrings;
// on its own it plays as SVStrings.play, or Pbind(\instrument, SVStrings.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgstrings.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVStrings : SynthVoice {
	*voiceName { ^\sdgstrings }
	*isDrum { ^false }

	*description {
		^"a string machine: one bright saw an octave doubled, thickened by a chorus of three modulated delays, the sound of the Solina."
	}

	*params {
		^[
			(name: \sdgchorus, range: "0 to 1", text: "how deep the chorus goes"),
			(name: \sdgcut, range: "30 to 18000 Hz", text: "the low pass"),
			(name: \sdgbright, range: "0 to 1", text: "how much of the octave above"),
			(name: \sdgatk, range: "0 to 4 s", text: "attack"),
			(name: \sdgrel, range: "0 to 4 s", text: "release"),
			(name: \sdgrate, range: "0.1 to 4 x", text: "how fast the chorus moves, 1 as made (0.6 Hz sweep, 6.3 Hz shimmer)"),
			(name: \sdgcurve, range: "-8 to 8", text: "the release's bend: -2 rounded (as made), 0 straight"),
			(name: \sdgkey, range: "0 to 1", text: "keytrack: 1 moves the cutoff an octave per octave around c5")
		]
	}

	*presets {
		^[
			(presetName: "solina"),	// 0 solina: the def's defaults
			(presetName: "dark", sdgchorus: 0.5, sdgcut: 1500, sdgbright: 0.2, sdgatk: 0.6, sdgrel: 1),	// 1 dark
			(presetName: "bright", sdgchorus: 0.7, sdgcut: 10000, sdgbright: 0.9, sdgatk: 0.15, sdgrel: 0.6),	// 2 bright
			(presetName: "slow", sdgcut: 4000, sdgbright: 0.4, sdgatk: 2.5, sdgrel: 3),	// 3 slow
			(presetName: "stab", sdgchorus: 0.4, sdgcut: 6000, sdgbright: 0.6, sdgatk: 0.01, sdgrel: 0.2),	// 4 stab
			(presetName: "dry", sdgchorus: 0, sdgcut: 4000, sdgbright: 0.7, sdgatk: 0.01, sdgrel: 0.1),	// 5 dry
			(presetName: "lush", sdgchorus: 1, sdgbright: 0.6, sdgatk: 0.4, sdgrel: 1.5),	// 6 lush
			(presetName: "cello", sdgchorus: 0.3, sdgcut: 1200, sdgbright: 0.1, sdgatk: 0.3, sdgrel: 0.6),	// 7 cello
			(presetName: "violins", sdgchorus: 0.7, sdgcut: 7000, sdgbright: 1, sdgatk: 0.3, sdgrel: 0.8),	// 8 violins
			(presetName: "pad", sdgchorus: 0.8, sdgcut: 2500, sdgbright: 0.3, sdgatk: 1.2, sdgrel: 2)	// 9 pad
		]
	}

	*graph { |output|

		^{ |out, sustain = 2, pan = 0.5, freq = 440, accelerate = 0,
			sdgchorus = 0.6, sdgcut = 5000, sdgbright = 0.5, sdgatk = 0.25, sdgrel = 0.5,
			sdgrate = 1, sdgcurve = -2, sdgkey = 0|
			var atk = sdgatk.max(0.001), rel = sdgrel.max(0.005);
			var fit = (sustain / (atk + rel)).min(1);
			// sdgcurve bends the release (and the attack the other way): -2 as it always was
			var curve = sdgcurve.clip(-8, 8), rate = sdgrate.clip(0.1, 4);
			var env = EnvGen.ar(Env([0, 1, 1, 0], [atk * fit, (sustain - ((atk + rel) * fit)).max(0), rel * fit], [curve.neg, 0, curve]), doneAction: 2);
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain);
			var dry = Saw.ar(pitch) + (Saw.ar(pitch * 2) * sdgbright);
			var lines = 3.collect { |i|
				// a slow sweep and a fast shimmer, a third of a turn apart
				var phase = i * 2pi / 3;
				var wobble = (SinOsc.kr(0.6 * rate, phase) * 0.002) + (SinOsc.kr(6.3 * rate, phase) * 0.0003);
				DelayL.ar(dry, 0.02, 0.009 + (wobble * sdgchorus))
			};
			var sig = [lines[0] + (lines[1] * 0.6), lines[2] + (lines[1] * 0.6)];
			sig = HPF.ar(sig, 180);
			// keytrack: 1 moves the cutoff an octave per octave around c5; 0, as before, not at all
			sig = LPF.ar(sig, (sdgcut * ((pitch / 261.6256) ** sdgkey.clip(0, 1))).clip(30, 18000));
			sig = (sig * 0.5).tanh * 0.85;
			output.(out, sig, pan, env);
		}
	}
}
