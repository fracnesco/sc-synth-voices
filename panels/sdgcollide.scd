// panels/sdgcollide.scd - what the collision voice's window shows (SynthVoiceWindow): the first
// object's modes as they ring, the seven objects, and the exciters against the ring.
(
var tables = [
	[1, 2.756, 5.404, 8.933, 13.344, 18.638, 24.815, 31.877, 39.82, 48.64, 58.35, 68.94],
	[1, 3.99, 9.95, 17.4, 26.9, 37.8, 50.2, 64.1, 79.6, 96.6, 115.2, 135.4],
	[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12],
	[1, 1.593, 2.136, 2.296, 2.653, 2.918, 3.156, 3.501, 3.6, 3.652, 4.06, 4.154],
	[1, 2.5, 4, 5, 6.5, 8.5, 9, 10, 12.5, 13, 14.5, 16],
	[1, 3, 5, 7, 9, 11, 13, 15, 17, 19, 21, 23],
	[1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 12]
];
var names = ["beam", "marimba", "string", "membrane", "plate", "pipe", "tube"];
var fall = { |decay| { |t| exp(t.neg * 6.9 / decay.max(0.001)) } };
// one object's modes, as the voice works them out: frequency, level, ring time
var modes = { |p, type, f0, decay, metal|
	var t = type.round.clip(0, 6).asInteger, bend = metal.linlin(0, 1, 1.0, 0.08), free = t >= 5;
	var rs = tables[t].collect { |r| r ** (1 + (p[\sdginharm] * 0.15)) };
	var amps = rs.collect { |r, k|
		var shape = sin(pi * (k + 1) * p[\sdgpos].linlin(0, 1, 0.5, 0.06)).abs;
		(r ** ((1 - p[\sdgbright]) * -1.6)) * if(free) { 1 } { shape } * ((f0 * r) < 16000).binaryValue
	};
	var top = amps.maxItem.max(0.0001);
	rs.collect { |r, k| (hz: f0 * r, level: amps[k] / top, ring: decay * (r ** bend.neg)) }
};
(
	colour: \aqua, key: 0,
	hint: "object - seven of them, struck by the mallet or rung by the noise; the second rings beside it or under it",
	panes: [
		(type: \partials, w: 1.3, title: "the modes, as they ring", lo: 40,
			list: { |p| var f0 = 261.6256 * (2 ** (p[\note] / 12));
				modes.(p, p[\sdgtype], f0, p[\sdgdecay], p[\sdgmetal]).collect { |m, k| (hz: m[\hz], level: m[\level].sqrt, fade: (m[\ring] / p[\sdgdecay]).clip(0.15, 1), label: if(k == 0) { "the note" }) }
				++ if(p[\sdgmix2] > 0.02) { modes.(p, p[\sdgtype2], f0 * p[\sdgtune2].midiratio, p[\sdgdecay2], p[\sdgmetal2]).collect { |m, k| (hz: m[\hz], level: m[\level].sqrt * p[\sdgmix2], colour: \wave, fade: 0.8, width: 1.5, label: if(k == 0) { "second" }) } } { [] } },
			readout: { |p| "% · rings % · %".format(names[p[\sdgtype].round.clip(0, 6).asInteger], SynthVoicePanes.format(p[\sdgdecay], "s"), if(p[\sdgmetal] > 0.6) { "metal: the highs ring on" } { "wood: the highs die first" }) }),
		(type: \stops, w: 1, title: "the object", names: names, pos: { |p| p[\sdgtype] / 6 },
			glyph: { |u, pos, p| var t = (pos * 6).round.asInteger, rs = tables[t];
				fall.(0.6).(u) * (rs.keep(5).collect { |r, k| sin(u * 40 * r) * (0.6 ** k) }.sum) * 0.6 },
			readout: { |p| if(p[\sdgmix2] > 0.02) { "and a % %".format(names[p[\sdgtype2].round.clip(0, 6).asInteger], if(p[\sdgcouple] > 0.5) { "under it" } { "beside it" }) } { "alone" } }),
		(type: \env, w: 0.9, title: "exciters and ring", len: { |p| p[\sustain].max(0.2) },
			curves: { |p| [
				(func: fall.(p[\sdgdecay]), label: "the ring"),
				(func: { |t| p[\sdgmallet].min(1) * fall.(p[\sdgstiff].linexp(0, 1, 0.03, 0.003)).(t) }, label: "mallet"),
				(func: { |t| var a = p[\sdgatk].max(0.001), r = p[\sdgrel].max(0.005), s = p[\sustain];
					p[\sdgbreath].min(1) * if(t < a) { t / a } { if(t > (s - r)) { ((s - t) / r).max(0) } { 1 } } }, label: "noise")] },
			readout: { |p| if(p[\sdgbreath] > 0) { "bowed or blown: held % long".format(SynthVoicePanes.format(p[\sustain], "s")) } { "struck" } })
	],
	macros: [
		(name: "brightness", text: "harder mallet, brighter modes", targets: [[\sdgstiff, 0.35], [\sdgbright, 0.3]]),
		(name: "timbre", text: "wood to metal, modes stretched", targets: [[\sdgmetal, 0.4], [\sdginharm, 0.2]]),
		(name: "time", text: "how long both ring", targets: [[\sdgdecay, 0.45], [\sdgdecay2, 0.35]]),
		(name: "movement", text: "wider, the second rings in", targets: [[\sdgwidth, 0.4], [\sdgmix2, 0.35]])
	],
	cards: [
		(title: "exciters", coloured: true, knobs: [
			(key: \sdgmallet, label: "mallet", size: \big, spec: ControlSpec(0, 4, \amp, 0, 1), sub: "1 as made"),
			(key: \sdgstiff, label: "stiff", spec: ControlSpec(0, 1), box: \pct, sub: "felt ↔ hard"),
			(key: \sdgbreath, label: "bow", spec: ControlSpec(0, 4, \amp, 0, 0), sub: "noise, held")]),
		(title: "object", coloured: true, knobs: [
			(key: \sdgtype, label: "object", size: \big, steps: [0, 1, 2, 3, 4, 5, 6], names: names, sub: "struck or blown"),
			(key: \sdgdecay, label: "decay", size: \big, spec: ControlSpec(0.05, 20, \exp, 0, 1.2, "s"), sub: "to -60 dB"),
			(key: \sdgmetal, label: "material", spec: ControlSpec(0, 1), box: \pct, sub: "wood ↔ metal"),
			(key: \sdgbright, label: "bright", spec: ControlSpec(0, 1), box: \pct, sub: "upper modes")]),
		(title: "second object", knobs: [
			(key: \sdgtype2, label: "object", steps: [0, 1, 2, 3, 4, 5, 6], names: names),
			(key: \sdgtune2, label: "tune", spec: ControlSpec(-24, 24, \lin, 0, 0, "st"), sub: "against the note"),
			(key: \sdgmix2, label: "level", spec: ControlSpec(0, 1), box: \pct, sub: "0 off"),
			(key: \sdgcouple, label: "how", switch: ["beside", "under"], values: [0, 1], sub: "parallel or serial")])
	],
	fold: (title: "more", knobs: [
		(key: \sdgclick, label: "chiff", spec: ControlSpec(0, 1), box: \pct, sub: "strike noise"),
		(key: \sdgpos, label: "hit", spec: ControlSpec(0, 1), box: \pct, sub: "centre ↔ edge"),
		(key: \sdgcolor, label: "colour", spec: ControlSpec(0, 1), box: \pct, sub: "the noise band"),
		(key: \sdgq, label: "narrow", spec: ControlSpec(0, 1), box: \pct),
		(key: \sdgatk, label: "attack", spec: ControlSpec(0.001, 4, \exp, 0, 0.01, "s")),
		(key: \sdgrel, label: "release", spec: ControlSpec(0.005, 4, \exp, 0, 0.3, "s")),
		(key: \sdginharm, label: "inharm", spec: ControlSpec(-1, 1, \lin, 0, 0), sub: "squeeze ↔ stretch"),
		(key: \sdgwidth, label: "width", spec: ControlSpec(0, 1), box: \pct),
		(key: \sdgdecay2, label: "decay 2", spec: ControlSpec(0.05, 20, \exp, 0, 0.6, "s")),
		(key: \sdgmetal2, label: "metal 2", spec: ControlSpec(0, 1), box: \pct)])
)
)
