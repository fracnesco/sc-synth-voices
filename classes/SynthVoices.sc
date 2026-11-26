// =====================================================================
// SynthVoices - the eleven pitched voices of sc-synth-voices, together.
// Each is a SynthVoice (sc-synth-kit): a class with its SynthDef, its
// parameters and its presets, playable on its own or, built for SuperDirt,
// from Tidal under its old name (sdgacid ... sdgsync, SuperDirtGUI's synths/).
//
//   SynthVoices.voices;                 // [SVAcid, SVChoir, ...]
//   SynthVoices.add(s);                 // every solo def on a server
//   SVPad.play((n: 3, note: 4, sustain: 2));
//   SVSupersaw.gui;                     // its window (sc-fx-kit)
//   Pbind(\instrument, SVAcid.soloName, \dur, 0.125, \note, Pseq([-24, -24, -12, -24], inf), \sustain, 0.2).play;
//
// Levels match SuperDirt at gain 1; amp 1 is that level. pan 0 to 1, as Tidal.
// note (or freq) plays the pitch: 0 is c5. A note lasts sustain seconds.
// =====================================================================

SynthVoices {
	*voices { ^SynthVoice.all.select { |c| c.name.asString.beginsWith("SV") } }

	*add { |server|
		this.voices.do { |v| v.soloDef.add };
		server !? { server.sync };
	}

	*names { ^this.voices.collect(_.voiceName) }
}
