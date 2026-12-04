package iscot.events.RegistrationEvent;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;

public class RegistrationEvent extends Event { // Permite ao sensor informar ao servidor que se pretende registar

	public RegistrationEvent(Areas area, Type type) {
		super(area, type);
		
	}

}
