package mundo.fimjogo;

import mundo.Mundo;

/**
 * Representa um objetivo de fim de jogo (de vitória ou de derrota).
 *
 * É o COMPONENTE do padrão Composite:
 * - os objetivos simples (folhas) implementam esta interface;
 * - os grupos de objetivos (compostos) também a implementam.
 * Assim, o FimJogo usa qualquer objetivo da mesma forma,
 * sem saber se é um objetivo sozinho ou um grupo deles.
 */
public interface Objetivo {
	
	 /**
     * @param m o mundo (nível) no seu estado atual: grelha, jogadas, tempo...
     * @return true se o objetivo foi atingido, false se ainda não
     */
	boolean atingido(Mundo m);

}
