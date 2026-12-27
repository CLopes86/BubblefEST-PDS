package bolha;

import java.util.ArrayList;
import java.util.List;

import prof.jogos2D.image.ComponenteVisual;

/**
 * DECORATOR + OBSERVER: bolha com projétil triplo.
 * Pode embrulhar qualquer tipo de bolha. Quando rebenta, avisa os
 * observadores registados de que o próximo projétil deve ser triplicado.
 *
 * Esta bolha é o "SUJEITO" do Observer: tem a lista de observadores
 * e avisa-os quando acontece alguma coisa.
 */
public class BolhaTriplo extends BolhaDecorator {

	// quem quer ser avisado quando esta bolha rebentar
	private List<ObservadorTriplo> observadores = new ArrayList<>();

	/**
	 * Cria a bolha triplo.
	 *
	 * @param bolha  a bolha que leva o triplo (qualquer tipo)
	 * @param imagem a imagem composta (bolha + desenho do triplo)
	 */
	public BolhaTriplo(Bolha bolha, ComponenteVisual imagem) {
		super(bolha, imagem);
	}

	/**
	 * Regista um observador (passa a ser avisado).
	 *
	 * @param o o observador a registar
	 */
	public void addObservador(ObservadorTriplo o) {
		observadores.add(o);
	}

	/**
	 * Remove um observador (deixa de ser avisado).
	 *
	 * @param o o observador a remover
	 */
	public void removerObservador(ObservadorTriplo o) {
		observadores.remove(o);
	}

	/**
	 * Rebenta a bolha de dentro e, se rebentou, avisa os observadores.
	 *
	 * @return true se rebentou
	 */
	@Override
	public boolean rebentar() {
		// se a bolha de dentro não rebentou (ex.: estava fechada), não avisa ninguém
		if (!super.rebentar())
			return false;

		avisarObservadores();
		return true;
	}

	/** Avisa todos os observadores de que o triplo foi ativado */
	private void avisarObservadores() {
		for (ObservadorTriplo o : observadores)
			o.triploAtivado();
	}
}