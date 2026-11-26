// SVCollide - a struck, bowed or blown object, modelled: a mallet and a noise exciter
// play one or two resonators, each a beam, marimba bar, string, membrane, plate, pipe or tube.
// A voice of sc-synth-voices (SynthVoice, sc-synth-kit), after Ableton's Collision.
// SuperDirt and Tidal call it sdgcollide; on its own it plays as SVCollide.play, or
// Pbind(\instrument, SVCollide.soloName, ...).

SVCollide : SynthVoice {
	*voiceName { ^\sdgcollide }
	*isDrum { ^false }

	*description {
		^"a struck, bowed or blown object, modelled after Ableton's Collision: a mallet and a noise exciter play one or two resonators - beam, marimba bar, string, membrane, plate, pipe or tube - in series (a bar over its tube) or side by side. marimbas, vibraphones, glass, bells, kalimbas, steel drums, bowed bars, blown pipes."
	}

	*params {
		^[
			(name: \sdgmallet, range: "0 to 4", text: "how hard the mallet strikes: 1 as made, 0 not at all"),
			(name: \sdgstiff, range: "0 to 1", text: "the mallet: 0 soft felt, a long dull impact; 1 hard, short and bright"),
			(name: \sdgclick, range: "0 to 1", text: "the strike's own noise, a felt mallet's chiff"),
			(name: \sdgbreath, range: "0 to 4", text: "the noise exciter: bowing, blowing, rubbing, held as long as the note; 0 none"),
			(name: \sdgcolor, range: "0 to 1", text: "the noise exciter's band, dark to bright"),
			(name: \sdgq, range: "0 to 1", text: "how narrow that band is"),
			(name: \sdgatk, range: "0 to 4 s", text: "the noise exciter's attack"),
			(name: \sdgrel, range: "0 to 4 s", text: "its release, inside the note"),
			(name: \sdgtype, range: "0 to 6", text: "the object: 0 beam, 1 marimba bar, 2 string, 3 membrane, 4 plate, 5 pipe, 6 tube"),
			(name: \sdgdecay, range: "0.05 to 20 s", text: "how long it rings, its lowest mode to -60 dB"),
			(name: \sdgmetal, range: "0 to 1", text: "the material: 0 wood, the highs die first; 1 metal or glass, they ring on"),
			(name: \sdgbright, range: "0 to 1", text: "how loud the upper modes are"),
			(name: \sdginharm, range: "-1 to 1", text: "the modes squeezed (below 0) or stretched (above)"),
			(name: \sdgpos, range: "0 to 1", text: "where it is hit: 0 the centre, odd modes only; 1 the edge, all of them"),
			(name: \sdgwidth, range: "0 to 1", text: "stereo width: the modes heard from two places"),
			(name: \sdgtype2, range: "0 to 6", text: "the second object, the same seven"),
			(name: \sdgtune2, range: "-24 to 24 semitones", text: "the second object's pitch against the note"),
			(name: \sdgdecay2, range: "0.05 to 20 s", text: "how long the second rings"),
			(name: \sdgmetal2, range: "0 to 1", text: "the second's material"),
			(name: \sdgmix2, range: "0 to 1", text: "how loud the second object is, 0 not at all"),
			(name: \sdgcouple, range: "0 to 1", text: "0 both objects struck side by side, 1 the first rings into the second (a bar over its tube)")
		]
	}

	*presets {
		^[
			(presetName: "marimba", unitDuration: 6),	// 0 marimba: the def's defaults, a bar over its tube
			(presetName: "vibraphone", unitDuration: 8, sdgmallet: 0.7, sdgstiff: 0.55, sdgclick: 0.05, sdgdecay: 4, sdgmetal: 0.92, sdgbright: 0.45, sdgpos: 0.25, sdgdecay2: 2.5, sdgmetal2: 0.9, sdgmix2: 0.25),	// 1 vibraphone
			(presetName: "glass", unitDuration: 8, sdgmallet: 2.8, sdgtype: 0, sdgstiff: 0.9, sdgclick: 0.1, sdgdecay: 3, sdgmetal: 1, sdgbright: 0.75, sdgpos: 0.6, sdgmix2: 0),	// 2 glass
			(presetName: "bell", unitDuration: 8, sdgmallet: 1.5, sdgtype: 4, sdgstiff: 0.8, sdgclick: 0.05, sdgdecay: 5, sdgmetal: 0.95, sdgbright: 0.55, sdginharm: 0.25, sdgpos: 0.7, sdgwidth: 0.6, sdgmix2: 0),	// 3 bell
			(presetName: "kalimba", unitDuration: 4, sdgtype: 0, sdgstiff: 0.7, sdgclick: 0.25, sdgdecay: 1.3, sdgmetal: 0.6, sdgbright: 0.35, sdgpos: 0.15, sdgtype2: 5, sdgdecay2: 0.3, sdgmix2: 0.25),	// 4 kalimba
			(presetName: "steel drum", unitDuration: 5, sdgmallet: 1.25, sdgtype: 3, sdgstiff: 0.6, sdgclick: 0.1, sdgdecay: 1.6, sdgmetal: 0.85, sdgbright: 0.6, sdgpos: 0.45, sdgtype2: 2, sdgtune2: 12, sdgdecay2: 1.2, sdgmetal2: 0.8, sdgmix2: 0.35, sdgcouple: 0),	// 5 steel drum
			(presetName: "bowed bar", sdgmallet: 0, sdgclick: 0, sdgbreath: 1, sdgcolor: 0.55, sdgq: 0.7, sdgatk: 0.4, sdgrel: 0.6, sdgtype: 0, sdgdecay: 3, sdgmetal: 0.9, sdgbright: 0.4, sdgpos: 0.3, sdgmix2: 0),	// 6 bowed bar
			(presetName: "blown pipe", sdgmallet: 0, sdgclick: 0, sdgbreath: 0.35, sdgcolor: 0.4, sdgq: 0.4, sdgatk: 0.08, sdgrel: 0.2, sdgtype: 5, sdgdecay: 0.8, sdgmetal: 0.5, sdgbright: 0.5, sdgmix2: 0),	// 7 blown pipe
			(presetName: "plucked string", unitDuration: 6, sdgmallet: 2.2, sdgstiff: 0.95, sdgclick: 0.15, sdgtype: 2, sdgdecay: 2.2, sdgmetal: 0.45, sdgbright: 0.6, sdgpos: 0.12, sdgwidth: 0.3, sdgmix2: 0),	// 8 plucked string
			(presetName: "membrane", unitDuration: 3, sdgmallet: 1.8, sdgstiff: 0.5, sdgclick: 0.3, sdgtype: 3, sdgdecay: 0.5, sdgmetal: 0.25, sdgbright: 0.5, sdgpos: 0.35, sdgtype2: 6, sdgtune2: -12, sdgdecay2: 0.3, sdgmix2: 0.3)	// 9 membrane
		]
	}

	*graph { |output|
		// each object's twelve modes, as ratios of its lowest: free-free beam, the marimba's
		// tuned bar (1:4:10, then the beam's spread), a string, a circular membrane (the
		// Bessel zeros), a square plate, a pipe open at one end (odd harmonics), a tube (all)
		var tables = [
			[1, 2.756, 5.404, 8.933, 13.344, 18.638, 24.815, 31.877, 39.82, 48.64, 58.35, 68.94],
			[1, 3.99, 9.95, 17.4, 26.9, 37.8, 50.2, 64.1, 79.6, 96.6, 115.2, 135.4],
			[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12],
			[1, 1.593, 2.136, 2.296, 2.653, 2.918, 3.156, 3.501, 3.6, 3.652, 4.06, 4.154],
			[1, 2.5, 4, 5, 6.5, 8.5, 9, 10, 12.5, 13, 14.5, 16],
			[1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23],
			[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
		];
		// pipe and tube are blown, not struck at a point: the hit position does not shape them
		var hitless = [0, 0, 0, 0, 0, 1, 1];
		// measured: each object struck alike reads up to 7 LU apart; these bring them to one level
		var typeGains = [-4.2, -5.9, -0.8, 1.5, -1.8, -1.1, 1.1].dbamp;
		// one object: twelve ringing modes, heard from two places (left, right)
		var object = { |input, type, f0, decay, metal, bright, inharm, posv, width|
			var t = type.round.clip(0, 6);
			var ratios = 12.collect { |k| Select.kr(t, tables.collect { |row| row[k] }) };
			var free = Select.kr(t, hitless);
			var stretched = ratios.collect { |r| r ** (1 + (inharm * 0.15)) };
			var freqs = stretched.collect { |r| f0 * r };
			var bend = metal.linlin(0, 1, 1.0, 0.08);
			var rings = stretched.collect { |r| decay * (r ** bend.neg) };
			var amps = stretched.collect { |r, k|
				var shape = sin(pi * (k + 1) * posv.linlin(0, 1, 0.5, 0.06)).abs;
				(r ** ((1 - bright) * -1.6)) * (shape + ((1 - shape) * free))
					* (freqs[k] < 16000) * (freqs[k] > 20)
			};
			var total = amps.sum.max(0.001);
			var side, other;
			// the modes share one level, however many sound: a centre hit or a dark setting is not quieter
			amps = amps / total;
			side = amps.collect { |a, k| a * (1 - (width * 0.6 * if(k.odd) { 1 } { 0 })) };
			other = amps.collect { |a, k| a * (1 - (width * 0.6 * if(k.even and: { k > 0 }) { 1 } { 0 })) };
			[DynKlank.ar(`[freqs, side, rings], input), DynKlank.ar(`[freqs, other, rings], input)] * Select.kr(t, typeGains)
		};
		^{ |out, sustain = 1, pan = 0.5, freq = 440, accelerate = 0,
			sdgmallet = 1, sdgstiff = 0.45, sdgclick = 0.15, sdgbreath = 0, sdgcolor = 0.5, sdgq = 0.3,
			sdgatk = 0.01, sdgrel = 0.3, sdgtype = 1, sdgdecay = 1.2, sdgmetal = 0.3, sdgbright = 0.5,
			sdginharm = 0, sdgpos = 0.3, sdgwidth = 0.4, sdgtype2 = 6, sdgtune2 = 0, sdgdecay2 = 0.6,
			sdgmetal2 = 0.5, sdgmix2 = 0.35, sdgcouple = 1|
			var pitch = freq * Line.kr(1, 1 + accelerate, sustain);
			var stiff = sdgstiff.clip(0, 1);
			// the mallet: a click whose length and top follow its hardness
			// a harder mallet is a shorter click; given back the energy it loses below, so it is brighter, not quieter
			var malletTime = stiff.linexp(0, 1, 0.006, 0.0004);
			var strike = LPF.ar(Decay2.ar(Impulse.ar(0), 0.0001, malletTime), stiff.linexp(0, 1, 500, 14000)) * (0.006 / malletTime).sqrt;
			var chiff = HPF.ar(WhiteNoise.ar, 1500) * EnvGen.ar(Env.perc(0.0005, 0.012 + ((1 - stiff) * 0.03), 1, -6)) * 0.3;
			// the noise exciter: a band of noise held for the note, attack and release fitted inside it
			var atk = sdgatk.clip(0.001, 4), rel = sdgrel.clip(0.005, 4), fit = (sustain / (atk + rel)).min(1);
			var held = EnvGen.ar(Env([0, 1, 1, 0], [atk * fit, (sustain - ((atk + rel) * fit)).max(0), rel * fit], [2, 0, -2]));
			var band = BPF.ar(WhiteNoise.ar, (sdgcolor.clip(0, 1).linexp(0, 1, 150, 12000) * ((pitch / 261.6256) ** 0.5)).clip(40, 16000), sdgq.clip(0, 1).linlin(0, 1, 1.5, 0.05));
			var decay = sdgdecay.clip(0.05, 20), decay2 = sdgdecay2.clip(0.05, 20);
			// a held noise rings a mode louder the longer it rings: level it by the ring time and pitch
			var bowGain = 1.5 / (decay * (pitch / 261.6256)).sqrt.max(0.05);
			var excite = (strike * sdgmallet.clip(0, 4)) + (chiff * sdgclick.clip(0, 1)) + (band * held * sdgbreath.clip(0, 4) * bowGain);
			var first = object.(excite, sdgtype, pitch, decay, sdgmetal.clip(0, 1), sdgbright.clip(0, 1), sdginharm.clip(-1, 1), sdgpos.clip(0, 1), sdgwidth.clip(0, 1));
			var couple = sdgcouple.clip(0, 1);
			// the second object: struck by the same exciters, or rung by the first (a bar over its tube)
			// a tube tuned to the bar resonates by its ring time and pitch: the feed is levelled by both
			var feed = 0.0006 / (decay2 * (pitch * sdgtune2.clip(-24, 24).midiratio / 261.6256)).sqrt.max(0.05);
			var into = (excite * (1 - couple)) + (first.sum * feed * couple);
			var second = object.(into, sdgtype2, pitch * sdgtune2.clip(-24, 24).midiratio, decay2, sdgmetal2.clip(0, 1), sdgbright.clip(0, 1), sdginharm.clip(-1, 1), sdgpos.clip(0, 1), sdgwidth.clip(0, 1));
			// the note's end: a short fade, so a ring cut by the note does not click
			var fade = (sustain * 0.2).clip(0.005, 0.06);
			var env = EnvGen.ar(Env([1, 1, 0], [(sustain - fade).max(0), fade]), doneAction: 2);
			var sig = LeakDC.ar(first + (second * sdgmix2.clip(0, 1)), 0.995) * 0.15;
			// rung out: free it, but not while the noise exciter is held or in its first 50 ms
			var alive = (held * (sdgbreath > 0)) + EnvGen.ar(Env([1, 1, 0], [0.05, 0]));
			DetectSilence.ar(sig.abs.sum + alive, 0.0001, 0.15, doneAction: 2);
			sig = (sig * 0.5).softclip * 2;
			output.(out, sig, pan, env);
		}
	}
}
