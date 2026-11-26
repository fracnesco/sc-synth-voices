// SVSync - a hard sync lead: one oscillator restarts another, and moving the second one's pitch makes the tearing, vocal sweep.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgsync;
// on its own it plays as SVSync.play, or Pbind(\instrument, SVSync.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgsync.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVSync : SynthVoice {
	*voiceName { ^\sdgsync }
	*isDrum { ^false }

	*description {
		^"a hard sync lead: one oscillator restarts another, and moving the second one's pitch makes the tearing, vocal sweep."
	}

	*params {
		^[
			(name: \sdgsync, range: "1 to 8 x", text: "where the second oscillator sits, as a ratio of the note"),
			(name: \sdgsweep, range: "0 to 10 x", text: "how far above that each note starts (0 is no sweep)"),
			(name: \sdgdecay, range: "0.01 to 2 s", text: "how fast the sweep comes down"),
			(name: \sdgcut, range: "30 to 18000 Hz", text: "a low pass, to take the edge off"),
			(name: \sdgq, range: "0 to 1", text: "resonance"),
			(name: \sdgvib, range: "0 to 1 semitones", text: "vibrato depth"),
			(name: \sdgrate, range: "0.1 to 12 Hz", text: "vibrato speed"),
			(name: \sdgslide, range: "-24 to 24 semitones", text: "a note starts this far away and glides home"),
			(name: \sdgglide, range: "0.01 to 1 s", text: "how long that glide takes"),
			(name: \sdgkey, range: "0 to 1", text: "keytrack: 1 moves the cutoff an octave per octave around c5"),
			(name: \sdgdrive, range: "0 to 1", text: "saturation: 0.3 as made, 0 nearly clean, 1 hard")
		]
	}

	*presets {
		^[
			(presetName: "sync lead"),	// 0 sync lead: the def's defaults
			(presetName: "tearing", sdgsync: 1.2, sdgsweep: 8, sdgdecay: 0.6),	// 1 tearing
			(presetName: "static", sdgsync: 2.5, sdgsweep: 0),	// 2 static
			(presetName: "vocal", sdgsync: 1.8, sdgsweep: 2, sdgdecay: 0.8, sdgcut: 3000, sdgq: 0.3, sdgvib: 0.25, sdgrate: 5),	// 3 vocal
			(presetName: "zap", sdgsync: 1, sdgsweep: 10, sdgdecay: 0.08, sdgcut: 12000),	// 4 zap
			(presetName: "dark", sdgcut: 1500, sdgq: 0.4),	// 5 dark
			(presetName: "screamer", sdgsync: 4, sdgsweep: 4, sdgdecay: 0.5, sdgcut: 10000, sdgq: 0.5),	// 6 screamer
			(presetName: "slow sweep", sdgsync: 1.2, sdgsweep: 6, sdgdecay: 1.8, sdgcut: 5000),	// 7 slow sweep
			(presetName: "vibrato", sdgsync: 2, sdgsweep: 1, sdgvib: 0.4, sdgrate: 6),	// 8 vibrato
			(presetName: "pluck", sdgsync: 3, sdgsweep: 5, sdgdecay: 0.05, sdgcut: 4000, sdgq: 0.3)	// 9 pluck
		]
	}

	*graph { |output|

		^{ |out, sustain = 0.5, pan = 0.5, freq = 440, accelerate = 0,
			sdgsync = 1.5, sdgsweep = 3, sdgdecay = 0.3, sdgcut = 7000, sdgq = 0.1,
			sdgvib = 0, sdgrate = 5.5, sdgslide = 0, sdgglide = 0.06,
			sdgkey = 0, sdgdrive = 0.3|
			var env = EnvGen.ar(Env([0, 1, 1, 0], [0.003, (sustain - 0.023).max(0.001), 0.02]), doneAction: 2);
			var sweep = EnvGen.ar(Env.perc(0.001, sdgdecay, 1, -4));
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain) * XLine.kr(sdgslide.midiratio, 1, sdgglide) * (SinOsc.kr(sdgrate) * sdgvib).midiratio;
			var ratio = sdgsync.max(1) + (sdgsweep * sweep);
			var sig = SyncSaw.ar(pitch, pitch * ratio), gain;
			sig = LeakDC.ar(sig);
			// keytrack: 1 moves the cutoff an octave per octave around c5; 0, as before, not at all
			sig = RLPF.ar(sig, (sdgcut * ((pitch / 261.6256) ** sdgkey.clip(0, 1))).clip(30, 18000), 1 - (sdgq.clip(0, 1) * 0.9));
			// drive: 0.3 is the gain of 1.2 it always had; each 0.1 more doubles it, less halves it,
			// its level half compensated (exactly 1 at 0.3)
			gain = 1.2 * (2 ** ((sdgdrive.clip(0, 1) - 0.3) * 10));
			sig = (sig * gain).tanh * (0.8 * ((1.2 / gain) ** 0.5));
			output.(out, sig, pan, env);
		}
	}
}
