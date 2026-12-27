// XiiSCFreqScope: SuperCollider's own FreqScopeView, but showing the sum of two channels
// (the original was SCFreqScope by Lance Putnam, adapted by ixi)

XiiSCFreqScope : FreqScopeView {

	*initClass {
		StartUp.add({
			2.do({arg mode; // 0 = linear, 1 = logarithmic
				SynthDef("XiiFreqScope" ++ mode, { arg in=0, fftBufSize = 2048, scopebufnum=1, rate=4, dbFactor = 0.02;
					var signal, chain, phasor, halfSamples, phase, fftbufnum;
					phase = 1 - (rate * fftBufSize.reciprocal);
					fftbufnum = LocalBuf(fftBufSize, 1);
					halfSamples = BufSamples.ir(fftbufnum) * 0.5;
					signal = Mix.ar(In.ar(in, 2));
					chain = FFT(fftbufnum, signal, hop: 0.75, wintype: 1);
					chain = PV_MagSmear(chain, 1);
					phasor = if(mode == 0, {
						LFSaw.ar(rate/BufDur.ir(fftbufnum), phase, halfSamples - 1, halfSamples + 1);
					}, {
						halfSamples.pow(LFSaw.ar(rate/BufDur.ir(fftbufnum), phase, 0.5, 0.5)) * 2;
					});
					phasor = phasor.round(2); // the evens are magnitude
					ScopeOut2.ar(((BufRd.ar(1, fftbufnum, phasor, 1, 1) * 0.00285).ampdb * dbFactor) + 1,
						scopebufnum, fftBufSize/rate);
				}, [\kr, \ir, \ir, \ir, \kr]).add;
			});
		});
	}

	*new { arg parent, bounds;
		bounds.width = 511;
		^super.new(parent, bounds, Server.default).specialSynthDef_("XiiFreqScope0");
	}

	freqMode_ { arg mode;
		specialSynthDef = "XiiFreqScope" ++ mode.asInteger.clip(0, 1);
		super.freqMode_(mode);
	}
}
