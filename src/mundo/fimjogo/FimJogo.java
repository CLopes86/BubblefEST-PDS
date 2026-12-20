package mundo.fimjogo;


import mundo.Mundo;

/**
 * Classe responsável por determinar se o nível acabou com vitória ou derrota
 */
public class FimJogo {
	private Objetivo vitoria;
	private Objetivo derrota;

	/**
	 * Cria o fim de jogo
	 * 
	 * @param vitoria      o critério de vitória
	 * @param campoVitoria o campo para o critério de vitória (pode ser a cor para
	 *                     remover, a cor para deixar, etc)
	 * @param derrota      o critério de derrota
	 * @param campoDerrota o campo para o critério de derrota (pode ser o número de
	 *                     jogadas, tempo limite, etc)
	 */
	public FimJogo(Objetivo vitoria, Objetivo derrota) {
		this.vitoria = vitoria;
		this.derrota = derrota;
		
	}

	/**
	 * Indica se o jogo acabou ou se continua
	 * 
	 * @param m o mundo no seu estado atual
	 * @return o tipo de fim de jogo
	 */
	public FimJogoResult acabou(Mundo m) {
		if (perdeu(m))
			return FimJogoResult.DERROTA;
		if (ganhou(m))
			return FimJogoResult.VITORIA;
		return FimJogoResult.CONTINUA;
	}

	/**
	 * Indica se ganhou o jogo, isto é, se se atingiu o objetivo de vitória
	 * 
	 * @param m o mundo no seu estado atual
	 * @return true se atingiu o critério de vitória
	 */
	private boolean ganhou(Mundo m) {
		return vitoria.atingido(m);
	}

	/**
	 * Indica se perdeu o jogo, isto é, se se atingiu o objetivo de derrota
	 * 
	 * @param m o mundo no seu estado atual
	 * @return true se atingiu o critério de derrota
	 */
	private boolean perdeu(Mundo m) {
		return derrota.atingido(m);
	}
}
