// OSCresponder and OSCresponderNode are deprecated in SuperCollider. This keeps their
// interface (the function gets time, responder, message) on top of OSCFunc.

XiiOSCresponder {
	var addr, cmdName, <>action, oscfunc;

	*new {arg addr, cmdName, action;
		^super.newCopyArgs(addr, cmdName.asString, action);
	}

	add {
		if(oscfunc.isNil, {
			oscfunc = OSCFunc({arg msg, time; action.value(time, this, msg) }, cmdName, addr);
			oscfunc.permanent_(true); // like OSCresponder, survive Cmd-Period
		});
	}

	remove {
		oscfunc.free;
		oscfunc = nil;
	}
}
