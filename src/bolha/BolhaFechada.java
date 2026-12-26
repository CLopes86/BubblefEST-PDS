package bolha;

import prof.jogos2D.image.ComponenteVisual;

/**
 * DECORATOR: bolha fechada com uma corrente (nível 0 a 3).
 * Pode embrulhar qualquer tipo de bolha.
 * Quando lhe mandam rebentar: se ainda tem correntes, perde uma e não rebenta;
 * no nível 0, rebenta a bolha de dentro.
 */
public class BolhaFechada extends BolhaDecorator {

	// quantas correntes ainda tem (0 a 3)
	private int nivel;

	// imagens[n] = imagem da bolha com n correntes
	private ComponenteVisual[] imagens;

	/**
	 * Cria a bolha fechada.
	 *
	 * @param bolha   a bolha que fica fechada (qualquer tipo)
	 * @param nivel   o nível inicial da corrente (1 a 3)
	 * @param imagens as imagens para cada nível (índice = nº de correntes)
	 */
	public BolhaFechada(Bolha bolha, int nivel, ComponenteVisual[] imagens) {
		// a mãe guarda a bolha e mostra a imagem do nível inicial
		super(bolha, imagens[nivel]);
		this.nivel = nivel;
		this.imagens = imagens;
	}

	/**
	 * Se ainda tem correntes, perde uma e não rebenta.
	 * No nível 0, rebenta a bolha de dentro.
	 *
	 * @return true só se rebentou mesmo
	 */
	@Override
	public boolean rebentar() {
		if (nivel > 0) {
			nivel--;                       // perde uma corrente
			setImagem(imagens[nivel]);     // mostra menos uma corrente
			return false;                  // ainda não rebentou
		}
		// sem correntes: comportamento normal da bolha de dentro
		return super.rebentar();
	}
}