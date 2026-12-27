XiiSettings {	
	
	var settingsDict;
	
	*new { 
		^super.new.initXiiSettings;
	}
		
	initXiiSettings {
		var file;
		if(Object.readArchive(XQ.preferencesPath("presets.ixi")).isNil, {
			settingsDict = IdentityDictionary.new;
			"ixi-NOTE: NO WORRIES! 'presets.ixi' gets created when you store a preset".postln;
		}, {
			settingsDict = Object.readArchive(XQ.preferencesPath("presets.ixi"))
		});
	}
	
	storeSetting { arg settingName;
		var setting, file;
		"*********** STORE PRESET ******************".postln;
		setting = List.new; // not using dict because of name
		//[\widlist, XQ.globalWidgetList].postln;
		XQ.globalWidgetList.do({arg widget, i;
			if(widget.respondsTo(\getState).not and: { widget.tryPerform(\xiigui).isNil }, {
				// scopes, meters and the like have no settings to store
			}, {
			if(widget.xiigui.isNil, { // if widget does not have a GUI abstraction
				if(widget.asString[0] == $a, {
					setting.add([widget.asString.replace("a ",\), widget.getState]);
				},{
					setting.add([widget.asString.replace("class ",\), widget.getState]);
				});
			}, {
				setting.add([widget.asString.replace("a ",\), widget.xiigui.getState]);
			});
			});
		});
		settingsDict.add(settingName.asSymbol -> setting);
		settingsDict.writeArchive(XQ.preferencesPath("presets.ixi"));
	}	
	
	getSetting { arg name;
		var setting;
		setting = settingsDict.at(name.asSymbol);
		
	}
	
	getSettingsList {
		^settingsDict.keys.asArray.sort;
	}
	
	loadSetting {arg name;
		var setting;
		"*********** LOAD PRESET ******************".postln;
		this.clearixiQuarks; // turn all quarks off and empty the screen
		setting = settingsDict.at(name.asSymbol);
		//[\setting, setting].postln;
		XQ.globalWidgetList = List.new;
		setting.do({arg widget, i;
			var channels, effectCodeString; 
			//[\widget, widget].postln;
			channels = widget[1][0];
			effectCodeString = widget[0]++".new(Server.default,"++channels++","++widget[1].asCompileString++")";
			XQ.globalWidgetList.add( effectCodeString.interpret );
		});
	}
	
	clearixiQuarks {
		// closing a window takes its widget off the list, so go through a copy
		XQ.globalWidgetList.copy.do({arg widget; // close all active windows
			if(widget.tryPerform(\xiigui).isNil, { // if widget does not have a GUI abstraction
				widget.tryPerform(\win) !? { widget.win.close };
			}, {
				widget.xiigui.win.close;
			});
		});
	}
	
	removeSetting {arg settingName;
		settingsDict.removeAt(settingName.asSymbol);
		settingsDict.writeArchive(XQ.preferencesPath("presets.ixi"));
	}

}

