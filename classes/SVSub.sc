// SVSub - a sub bass: a sine, a quick drop in pitch to give it a front, and drive for the harmonics that let small speakers hear it.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgsub;
// on its own it plays as SVSub.play, or Pbind(\instrument, SVSub.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgsub.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVSub : SynthVoice {
	*voiceName { ^\sdgsub }
	*isDrum { ^false }

	*description {
		^"a sub bass: a sine, a quick drop in pitch to give it a front, and drive for the harmonics that let small speakers hear it."
	}

	*params {
		^[
			(name: \sdgpunch, range: "0 to 24 semitones", text: "how far above the note it starts"),
			(name: \sdgdecay, range: "0.01 to 0.5 s", text: "how fast it falls to the note"),
			(name: \sdgdrive, range: "0 to 1", text: "saturation, 0 a clean sine, 1 nearly a square"),
			(name: \sdgupper, range: "0 to 1", text: "a sine an octave up, under the drive: small speakers hear it"),
			(name: \sdgtone, range: "100 to 8000 Hz", text: "the low pass after the drive, 1500 as made"),
			(name: \sdgatk, range: "0.001 to 2 s", text: "attack, 2 ms as made"),
			(name: \sdgrel, range: "0.005 to 4 s", text: "release, 20 ms as made (the note's sustain still ends it)")
		]
	}

	*presets {
		^[
			(presetName: "sub"),	// 0 sub: the def's defaults
			(presetName: "clean sine", sdgpunch: 0, sdgdrive: 0),	// 1 clean sine
			(presetName: "808 bass", sdgpunch: 12, sdgdecay: 0.08, sdgdrive: 0.3),	// 2 808 bass
			(presetName: "punchy", sdgpunch: 24, sdgdecay: 0.03, sdgdrive: 0.4),	// 3 punchy
			(presetName: "dirty", sdgpunch: 7, sdgdecay: 0.05, sdgdrive: 0.8),	// 4 dirty
			(presetName: "square", sdgpunch: 0, sdgdrive: 1),	// 5 square
			(presetName: "slow drop", sdgpunch: 12, sdgdecay: 0.3, sdgdrive: 0.2),	// 6 slow drop
			(presetName: "click", sdgpunch: 24, sdgdecay: 0.01, sdgdrive: 0.1),	// 7 click
			(presetName: "warm", sdgpunch: 3, sdgdecay: 0.06, sdgdrive: 0.5),	// 8 warm
			(presetName: "dive", sdgpunch: 24, sdgdecay: 0.5, sdgdrive: 0.3)	// 9 dive
		]
	}

	*graph { |output|

		^{ |out, sustain = 0.5, pan = 0.5, freq = 55, accelerate = 0,
			sdgpunch = 7, sdgdecay = 0.04, sdgdrive = 0.2, sdgupper = 0, sdgtone = 1500, sdgatk = 0.002, sdgrel = 0.02|
			var atk = sdgatk.clip(0.001, 2), rel = sdgrel.clip(0.005, 4);
			// written so that the defaults give exactly the old 2 ms / 20 ms envelope
			var env = EnvGen.ar(Env([0, 1, 1, 0], [atk, (sustain - 0.022 - (atk - 0.002) - (rel - 0.02)).max(0.001), rel]), doneAction: 2);
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain) * XLine.kr(sdgpunch.midiratio, 1, sdgdecay);
			var sig = SinOsc.ar(pitch) + (SinOsc.ar(pitch * 2) * sdgupper.clip(0, 1) * 0.5);
			sig = (sig * (1 + (sdgdrive * 6))).tanh;
			sig = LPF.ar(sig, sdgtone.clip(100, 8000)) * 0.8;
			output.(out, sig, pan, env);
		}
	}
}
