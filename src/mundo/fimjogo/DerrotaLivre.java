package mundo.fimjogo;

import mundo.Mundo;

/**
 * Objetivo de DERROTA: modo livre, o jogador nunca perde.
 * No ficheiro .nvl aparece como: LIVRE
 *
 * É uma FOLHA do padrão Composite.
 * Existe para que o FimJogo tenha sempre um objetivo de derrota
 * a quem perguntar (assim nunca fica null).
 */
public class DerrotaLivre implements Objetivo {

	  /**
     * Nunca é atingido: no modo livre não há forma de perder.
     *
     * @param m o mundo no estado atual (não é usado, mas a interface obriga a recebê-lo)
     * @return sempre false
     */
	@Override
	public boolean atingido(Mundo m) {
		// TODO Auto-generated method stub
		return false;
	}

}
