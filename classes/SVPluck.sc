// SVPluck - a plucked string: a burst of noise rings in a short delay (Karplus-Strong).
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit). SuperDirt and Tidal call it sdgpluck;
// on its own it plays as SVPluck.play, or Pbind(\instrument, SVPluck.soloName, ...).
// Converted from SuperDirtGUI's synths/sdgpluck.scd: the SynthDef function is that file's, word
// for word, its last line handing the signal to output instead of DirtPan.

SVPluck : SynthVoice {
	*voiceName { ^\sdgpluck }
	*isDrum { ^false }

	*description {
		^"a plucked string: a burst of noise rings in a short delay (Karplus-Strong). guitars, harps, kalimbas, depending on the two knobs."
	}

	*params {
		^[
			(name: \sdgdecay, range: "0.1 to 10 s", text: "how long the string rings"),
			(name: \sdgdamp, range: "0 to 1", text: "how fast the highs die, 0 bright to 1 dull"),
			(name: \sdgbright, range: "0 to 1", text: "how sharp the pluck is, 0 soft to 1 hard"),
			(name: \sdgpos, range: "0 to 0.5", text: "where it is plucked: 0 at the end (as made), 0.5 the middle, hollow"),
			(name: \sdgwood, range: "0 to 1", text: "a wooden body under the string: two low resonances blended in (0 as made)"),
			(name: \sdgdrift, range: "0 to 1", text: "the string wanders slowly in pitch (0 as made)")
		]
	}

	*presets {
		^[
			(presetName: "guitar"),	// 0 guitar: the def's defaults
			(presetName: "harp", sdgdecay: 4, sdgdamp: 0.15, sdgbright: 0.4),	// 1 harp
			(presetName: "kalimba", sdgdecay: 1.2, sdgdamp: 0.6, sdgbright: 0.2),	// 2 kalimba
			(presetName: "muted", sdgdecay: 0.3, sdgdamp: 0.8, sdgbright: 0.5),	// 3 muted
			(presetName: "steel", sdgdecay: 2.5, sdgdamp: 0.05, sdgbright: 0.7),	// 4 steel
			(presetName: "nylon", sdgdecay: 2.5, sdgdamp: 0.55, sdgbright: 0.35),	// 5 nylon
			(presetName: "koto", sdgdecay: 1.8, sdgdamp: 0.2, sdgbright: 0.9),	// 6 koto
			(presetName: "pizzicato", sdgdecay: 0.6, sdgdamp: 0.45, sdgbright: 0.7),	// 7 pizzicato
			(presetName: "bass", sdgdecay: 1.5, sdgdamp: 0.7, sdgbright: 0.8),	// 8 bass
			(presetName: "ringing", sdgdecay: 10, sdgdamp: 0.25, sdgbright: 0.5)	// 9 ringing
		]
	}

	*graph { |output|

		^{ |out, sustain = 1, pan = 0.5, freq = 440, accelerate = 0,
			sdgdecay = 2.5, sdgdamp = 0.3, sdgbright = 0.6, sdgpos = 0, sdgwood = 0, sdgdrift = 0|
			var env = EnvGen.ar(Env([1, 1, 0], [(sustain - 0.02).max(0.001), 0.02]), doneAction: 2);
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain);
			var damp = sdgdamp.clip(0, 0.99);
			// the string's filter makes it longer by its phase delay at the note: take that off or it goes flat
			var w = 2pi * pitch.max(20) * SampleDur.ir;
			var lag = atan2(damp * sin(w), 1 - (damp * cos(w))) / w;
			var delay = (pitch.max(20).reciprocal - (lag * SampleDur.ir)).max(SampleDur.ir * 2);
			var burst = WhiteNoise.ar * EnvGen.ar(Env.perc(0.001, freq.reciprocal * 2, 1, -2));
			var pos = sdgpos.clip(0, 0.5), wood = sdgwood.clip(0, 1), sig;
			// plucked at pos of the string: the burst minus itself pos of a period later, a comb (0: untouched)
			burst = burst - (DelayC.ar(burst, 0.05, pos * pitch.max(20).reciprocal) * (pos > 0));
			sig = LPF.ar(burst, 800 * (2 ** (sdgbright.clip(0, 1) * 4.5)));
			// drift: a slow sine on the string's length, up to a fifth of a semitone (1 at 0)
			sig = Pluck.ar(sig, Impulse.kr(0), 0.05, delay * (SinOsc.kr(0.37, 0.5) * sdgdrift.clip(0, 1) * -0.2).midiratio, sdgdecay, damp);
			sig = LeakDC.ar(sig);
			// a wooden body: two low resonances added by wood (0 adds nothing)
			sig = sig + ((BPF.ar(sig, 190, 0.4, 2.5) + BPF.ar(sig, 440, 0.5, 1.5)) * wood);
			sig = (sig * 5).tanh * 0.9; // the pluck's edge saturates, the string underneath comes up
			output.(out, sig, pan, env);
		}
	}
}
