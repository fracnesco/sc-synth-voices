// SVReese - the reese bass of drum and bass: detuned saws that beat against each other, a clean sine holding the bottom, some drive.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgreese;
// on its own it plays as SVReese.play, or Pbind(\instrument, SVReese.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgreese.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVReese : SynthVoice {
	*voiceName { ^\sdgreese }
	*isDrum { ^false }

	*description {
		^"the reese bass of drum and bass: detuned saws that beat against each other, a clean sine holding the bottom, some drive."
	}

	*params {
		^[
			(name: \sdgdetune, range: "0 to 1 semitones", text: "how far apart the saws are (0.1 slow, 0.5 nasty)"),
			(name: \sdgsub, range: "0 to 1", text: "how much of the sine"),
			(name: \sdgcut, range: "30 to 18000 Hz", text: "the low pass with its envelope closed"),
			(name: \sdgq, range: "0 to 1", text: "resonance"),
			(name: \sdgenv, range: "0 to 1", text: "how far each note opens the filter (6 octaves at 1)"),
			(name: \sdgdecay, range: "0.01 to 2 s", text: "how fast it closes again"),
			(name: \sdgdrive, range: "0 to 1", text: "saturation"),
			(name: \sdgkey, range: "0 to 1", text: "keytrack: 1 moves the cutoff an octave per octave around c5"),
			(name: \sdgdrift, range: "0 to 1", text: "the saws wander slowly in pitch, up to a fifth of a semitone")
		]
	}

	*presets {
		^[
			(presetName: "reese"),	// 0 reese: the def's defaults
			(presetName: "slow beat", sdgdetune: 0.08, sdgsub: 0.7, sdgcut: 400, sdgq: 0.15, sdgenv: 0.1, sdgdrive: 0.3),	// 1 slow beat
			(presetName: "nasty", sdgdetune: 0.5, sdgsub: 0.4, sdgcut: 900, sdgq: 0.4, sdgenv: 0.3, sdgdecay: 0.3, sdgdrive: 0.9),	// 2 nasty
			(presetName: "sub heavy", sdgdetune: 0.15, sdgsub: 1, sdgcut: 250, sdgq: 0.1, sdgenv: 0.1, sdgdrive: 0.2),	// 3 sub heavy
			(presetName: "growl", sdgdetune: 0.35, sdgsub: 0.5, sdgcut: 300, sdgq: 0.75, sdgenv: 0.7, sdgdecay: 0.4, sdgdrive: 0.8),	// 4 growl
			(presetName: "bright", sdgdetune: 0.25, sdgsub: 0.3, sdgcut: 2500, sdgdrive: 0.5),	// 5 bright
			(presetName: "pluck", sdgdetune: 0.15, sdgcut: 200, sdgq: 0.4, sdgenv: 0.8, sdgdecay: 0.12),	// 6 pluck
			(presetName: "wide", sdgdetune: 1, sdgsub: 0.5, sdgcut: 800, sdgdrive: 0.5),	// 7 wide
			(presetName: "clean", sdgdetune: 0.1, sdgsub: 0.8, sdgcut: 600, sdgq: 0, sdgenv: 0, sdgdrive: 0),	// 8 clean
			(presetName: "acid", sdgsub: 0.4, sdgcut: 350, sdgq: 0.85, sdgenv: 0.6, sdgdecay: 0.25, sdgdrive: 0.6)	// 9 acid
		]
	}

	*graph { |output|

		^{ |out, sustain = 0.5, pan = 0.5, freq = 55, accelerate = 0,
			sdgdetune = 0.2, sdgsub = 0.6, sdgcut = 500, sdgq = 0.2, sdgenv = 0.2, sdgdecay = 0.2, sdgdrive = 0.4,
			sdgkey = 0, sdgdrift = 0|
			var env = EnvGen.ar(Env([0, 1, 1, 0], [0.004, (sustain - 0.024).max(0.001), 0.02]), doneAction: 2);
			var sweep = EnvGen.ar(Env.perc(0.001, sdgdecay, 1, -4));
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain);
			// keytrack: 1 moves the cutoff an octave per octave around c5; 0, as before, not at all
			var cutoff = sdgcut * (2 ** (sdgenv * 6 * sweep)) * ((pitch / 261.6256) ** sdgkey.clip(0, 1));
			// each saw drifts on a slow sine of its own; at 0 every factor is exactly 1
			var drift = { |rate, phase| (SinOsc.kr(rate, phase) * sdgdrift.clip(0, 1) * 0.2).midiratio };
			var saws = [
				Saw.ar(pitch * sdgdetune.midiratio * drift.(0.071, 0)) + Saw.ar(pitch * (sdgdetune * -0.6).midiratio * drift.(0.113, 1)),
				Saw.ar(pitch * sdgdetune.neg.midiratio * drift.(0.089, 2)) + Saw.ar(pitch * (sdgdetune * 0.6).midiratio * drift.(0.131, 3))
			] * 0.5;
			var sig = MoogFF.ar(saws, cutoff.clip(30, 18000), sdgq.clip(0, 1) * 3.6);
			sig = sig + (SinOsc.ar(pitch) * sdgsub); // down the middle, so the low end stays mono
			sig = (sig * (1 + (sdgdrive * 3))).tanh * 0.8;
			output.(out, sig, pan, env);
		}
	}
}
