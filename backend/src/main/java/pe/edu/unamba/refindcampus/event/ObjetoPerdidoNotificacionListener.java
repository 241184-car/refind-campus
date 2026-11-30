package pe.edu.unamba.refindcampus.event;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import pe.edu.unamba.refindcampus.service.NotificacionService;

@Component
public class ObjetoPerdidoNotificacionListener {

	private final NotificacionService notificacionService;

	public ObjetoPerdidoNotificacionListener(NotificacionService notificacionService) {
		this.notificacionService = notificacionService;
	}

	@Async
	@TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
	public void onObjetoPerdidoCreado(ObjetoPerdidoCreadoEvent event) {
		notificacionService.notificarObjetoPerdido(event.objeto());
	}
}
