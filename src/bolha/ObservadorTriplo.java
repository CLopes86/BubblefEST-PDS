package bolha;


/**
 * OBSERVER: quem quer ser avisado quando uma bolha triplo rebenta.
 * A bolha só conhece esta interface, por isso não fica presa
 * a quem a está a observar (Mundo, som, placar...).
 */
public interface ObservadorTriplo {
	
	void triploAtivado();

}
