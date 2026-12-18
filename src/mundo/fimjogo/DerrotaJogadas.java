package mundo.fimjogo;

import mundo.Mundo;

/**
 * Objetivo de DERROTA: limite de jogadas.
 * No ficheiro .nvl aparece como: JOGADAS,n  (n = número máximo de jogadas)
 *
 * É uma FOLHA do padrão Composite.
 */
public class DerrotaJogadas implements Objetivo {
	private int maxJogadas;

	/**
     * CONSTRUTOR: cria o objetivo e guarda o limite de jogadas.
     *
     * @param maxJogadas o número máximo de jogadas permitidas
     */
	public DerrotaJogadas(int maxJogadas) {
		this.maxJogadas = maxJogadas;
		
	
		/**
	     * O objetivo de derrota é atingido (o jogador perde) quando
	     * as jogadas feitas passam do limite.
	     *
	     * @param m o mundo no estado atual
	     * @return true se já fez mais jogadas do que as permitidas
	     */
	}
	@Override
	public boolean atingido(Mundo m) {
		// TODO Auto-generated method stub
		return m.numJogadasFeitas() > maxJogadas;
	}

}
