package mundo.fimjogo;

import java.util.List;
import java.awt.Point;

import bolha.Cor;
import mundo.Mundo;

/**
 * Classe responsável por determinar se o nível acabou com vitória ou derrota
 */
public class FimJogo {
	private ObjetivoVitoria vitoria;
	private Object campoVitoria;
	private ObjetivoDerrota derrota;
	private Object campoDerrota;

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
	public FimJogo(ObjetivoVitoria vitoria, Object campoVitoria,
			ObjetivoDerrota derrota, Object campoDerrota) {
		this.vitoria = vitoria;
		this.campoVitoria = campoVitoria;
		this.derrota = derrota;
		this.campoDerrota = campoDerrota;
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
		switch (vitoria) {
			case BOLHA:
				Point posBola = (Point) campoVitoria;
				return m.getGrelha().getBolha(posBola) == null;
			case COR:
				Cor corAlvo = (Cor) campoVitoria;
				return !m.getGrelha().coresPresentes().contains(corAlvo);
			case SOCOR:
				Cor cor = (Cor) campoVitoria;
				List<Cor> cores = m.getGrelha().coresPresentes();
				return cores.size() == 1 && cores.contains(cor);
			case TODAS:
				return m.estaVazio();
			default:
				return false;
		}
	}

	/**
	 * Indica se perdeu o jogo, isto é, se se atingiu o objetivo de derrota
	 * 
	 * @param m o mundo no seu estado atual
	 * @return true se atingiu o critério de derrota
	 */
	private boolean perdeu(Mundo m) {
		switch (derrota) {
			case JOGADAS:
				int maxJogadas = (int) campoDerrota;
				return m.numJogadasFeitas() > maxJogadas;
			case LIVRE:
				return false;
			case SOCOR:
				Cor cor = (Cor) campoDerrota;
				return !m.getGrelha().coresPresentes().contains(cor);
			case TEMPO:
				int tempo = (int) campoDerrota;
				return m.tempoJogo() > tempo;
			default:
				return false;
		}
	}
}
