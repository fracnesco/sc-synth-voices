// SVSupersaw - the trance and big-room stack: seven saws, detuned unevenly the way Roland's JP-8000 did it, spread across the stereo field.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgsupersaw;
// on its own it plays as SVSupersaw.play, or Pbind(\instrument, SVSupersaw.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgsupersaw.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVSupersaw : SynthVoice {
	*voiceName { ^\sdgsupersaw }
	*isDrum { ^false }

	*description {
		^"the trance and big-room stack: seven saws, detuned unevenly the way Roland's JP-8000 did it, spread across the stereo field."
	}

	*params {
		^[
			(name: \sdgdetune, range: "0 to 1", text: "how far apart the saws are (1 is almost two semitones)"),
			(name: \sdgmix, range: "0 to 1", text: "the six outer saws against the middle one"),
			(name: \sdgwidth, range: "0 to 1", text: "0 mono, 1 as wide as it goes"),
			(name: \sdgcut, range: "30 to 18000 Hz", text: "the low pass with its envelope closed"),
			(name: \sdgq, range: "0 to 1", text: "resonance"),
			(name: \sdgenv, range: "0 to 1", text: "how far each note opens the filter (6 octaves at 1)"),
			(name: \sdgdecay, range: "0.01 to 2 s", text: "how fast it closes again"),
			(name: \sdgatk, range: "0 to 4 s", text: "attack"),
			(name: \sdgrel, range: "0 to 4 s", text: "release"),
			(name: \sdgcurve, range: "-8 to 8", text: "the release's bend: -2 rounded (as made), 0 straight"),
			(name: \sdgkey, range: "0 to 1", text: "keytrack: 1 moves the cutoff an octave per octave around c5"),
			(name: \sdgdrive, range: "0 to 1", text: "saturation: 0.3 as made, 0 clean, 1 hard"),
			(name: \sdgdrift, range: "0 to 1", text: "each saw wanders slowly in pitch")
		]
	}

	*presets {
		^[
			(presetName: "trance"),	// 0 trance: the def's defaults
			(presetName: "big room", sdgdetune: 0.5, sdgmix: 0.9, sdgwidth: 1, sdgcut: 9000, sdgrel: 0.2),	// 1 big room
			(presetName: "subtle", sdgdetune: 0.12, sdgmix: 0.5, sdgwidth: 0.6, sdgcut: 5000),	// 2 subtle
			(presetName: "pluck", sdgdetune: 0.3, sdgmix: 0.7, sdgwidth: 0.8, sdgcut: 700, sdgq: 0.3, sdgenv: 0.8, sdgdecay: 0.15),	// 3 pluck
			(presetName: "pad", sdgdetune: 0.3, sdgmix: 0.8, sdgwidth: 1, sdgcut: 3000, sdgatk: 1, sdgrel: 1.5),	// 4 pad
			(presetName: "mono", sdgdetune: 0.4, sdgmix: 0.8, sdgwidth: 0, sdgcut: 6000),	// 5 mono
			(presetName: "filtered", sdgcut: 2000, sdgq: 0.4, sdgenv: 0.3, sdgdecay: 0.5),	// 6 filtered
			(presetName: "wide", sdgdetune: 1, sdgmix: 1, sdgwidth: 1, sdgcut: 4000, sdgq: 0.2),	// 7 wide
			(presetName: "stab", sdgdetune: 0.4, sdgmix: 0.8, sdgcut: 2000, sdgq: 0.2, sdgenv: 0.6, sdgdecay: 0.12, sdgatk: 0.002),	// 8 stab
			(presetName: "lead", sdgdetune: 0.25, sdgmix: 0.6, sdgwidth: 0.7, sdgcut: 8000, sdgq: 0.2, sdgenv: 0.2, sdgdecay: 0.4, sdgatk: 0.01, sdgrel: 0.15)	// 9 lead
		]
	}

	*graph { |output|

		^{ |out, sustain = 1, pan = 0.5, freq = 440, accelerate = 0,
			sdgdetune = 0.35, sdgmix = 0.75, sdgwidth = 0.9, sdgcut = 7000, sdgq = 0.1, sdgenv = 0,
			sdgdecay = 0.3, sdgatk = 0.005, sdgrel = 0.05, sdgkey = 0, sdgcurve = -2, sdgdrive = 0.3, sdgdrift = 0|
			var atk = sdgatk.max(0.001), rel = sdgrel.max(0.005);
			var fit = (sustain / (atk + rel)).min(1); // both have to fit inside sustain
			// sdgcurve bends the release (and the attack the other way): -2 as it always was
			var curve = sdgcurve.clip(-8, 8);
			var env = EnvGen.ar(Env([0, 1, 1, 0], [atk * fit, (sustain - ((atk + rel) * fit)).max(0), rel * fit], [curve.neg, 0, curve]), doneAction: 2);
			var sweep = EnvGen.ar(Env.perc(0.001, sdgdecay, 1, -4));
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain);
			// keytrack: 1 moves the cutoff an octave per octave around c5; 0, as before, not at all
			var cutoff = sdgcut * (2 ** (sdgenv * 6 * sweep)) * ((pitch / 261.6256) ** sdgkey.clip(0, 1));
			// each saw drifts on a slow sine of its own, up to a fifth of a semitone at drift 1
			var drifts = #[0.071, 0.113, 0.089, 0, 0.097, 0.131, 0.077];
			var sig = #[-0.11002313, -0.06288439, -0.01952356, 0, 0.01991221, 0.06216538, 0.10745242].collect { |offset, i|
				var saw = Saw.ar(pitch * (1 + (offset * sdgdetune)) * (SinOsc.kr(drifts[i], i) * sdgdrift.clip(0, 1) * 0.2).midiratio);
				// Saw has no phase input: without this every note starts with all seven in line
				saw = DelayN.ar(saw, 0.025, Rand(0, freq.reciprocal.min(0.025)));
				saw * if(i == 3) { 1 - (sdgmix * 0.5) } { sdgmix };
			};
			sig = Splay.ar(sig, sdgwidth);
			sig = HPF.ar(sig, pitch * 0.7); // what makes it a supersaw and not a mud of saws
			sig = MoogFF.ar(sig, cutoff.clip(30, 18000), sdgq.clip(0, 1) * 3.6);
			// drive: 0.3 is the saturation it always had, 0 none at all (the same small-signal level),
			// above 0.3 up to six times as hard, its level kept
			sig = {
				var d = sdgdrive.clip(0, 1), wet = (d / 0.3).min(1), k = 1.2 * (1 + ((d - 0.3).max(0) / 0.7 * 6));
				var clean = sig * 1.56;
				clean + ((((sig * k).tanh * (1.56 / k)) - clean) * wet)
			}.value;
			output.(out, sig, pan, env);
		}
	}
}
