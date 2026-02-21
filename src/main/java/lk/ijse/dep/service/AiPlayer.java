package lk.ijse.dep.service;

import java.util.ArrayList;
import java.util.List;

public class AiPlayer extends Player {

    private static Board board;

    public AiPlayer(Board board) {
        super(board);
        AiPlayer.board = board;
    }

    @Override
    public void movePiece(int col) {
        BoardImpl currentState = new BoardImpl(board.getBoardUI());
        copyBoardState(board, currentState);

        int winningMove = checkWinningMove(currentState, Piece.GREEN);
        if (winningMove != -1) {
            col = winningMove;
        } else {
            int blockingMove = checkWinningMove(currentState, Piece.BLUE);
            if (blockingMove != -1) {
                col = blockingMove;
            } else {
                MctsAlgorithm mcts = new MctsAlgorithm(currentState);
                col = mcts.findBestMove();
            }
        }

        board.updateMove(col, Piece.GREEN);
        board.getBoardUI().update(col, false);

        Winner winner = board.findWinner();
        if (winner.getWinningPiece() != Piece.EMPTY) {
            board.getBoardUI().notifyWinner(winner);
        } else if(!board.existLegalMoves()) {
            board.getBoardUI().notifyWinner(new Winner(Piece.EMPTY));
        }
    }

    private int checkWinningMove(BoardImpl state, Piece piece) {
        for (int c = 0; c < Board.NUM_OF_COLS; c++) {
            if (state.isLegalMove(c)) {
                state.updateMove(c, piece);
                if (state.findWinner().getWinningPiece() == piece) {
                    state.undoMove(c);
                    return c;
                }
                state.undoMove(c);
            }
        }
        return -1;
    }

    private static void copyBoardState(Board source, BoardImpl target) {
        Piece[][] pieces = ((BoardImpl) source).getPieces();
        for (int c = 0; c < Board.NUM_OF_COLS; c++) {
            for (int r = 0; r < Board.NUM_OF_ROWS; r++) {
                if (pieces[c][r] != Piece.EMPTY) {
                    target.updateMove(c, pieces[c][r]);
                }
            }
        }
    }

    private static class MctsAlgorithm {
        private final BoardImpl rootState;
        private final Node root;
        private static final int SIMULATIONS = 4000;
        private static final double C = Math.sqrt(2);

        private static class Node {
            int col;
            Node parent;
            List<Node> children = new ArrayList<>();
            int visits = 0;
            int wins = 0;

            Node(int col, Node parent) {
                this.col = col;
                this.parent = parent;
            }

            double getUcb() {
                if (visits == 0) return Double.MAX_VALUE;
                double winRate = wins / (double) visits;
                double exploration = C * Math.sqrt(Math.log(parent.visits + 1) / visits);
                return winRate + exploration;
            }
        }

        public MctsAlgorithm(BoardImpl boardState) {
            this.rootState = boardState;
            this.root = new Node(-1, null);
        }

        public int findBestMove() {
            for (int i = 0; i < SIMULATIONS; i++) {
                BoardImpl stateCopy = new BoardImpl(null);
                copyBoardState(rootState, stateCopy);
                Node selected = select(root, stateCopy);
                int result = simulate(stateCopy);
                backpropagate(selected, result);
            }

            Node bestChild = null;
            int maxVisits = -1;
            for (Node child : root.children) {
                if (child.visits > maxVisits) {
                    maxVisits = child.visits;
                    bestChild = child;
                }
            }
            return bestChild != null ? bestChild.col : getRandomLegalMove(rootState);
        }

        private Node select(Node node, BoardImpl state) {
            while (true) {
                if (!fullyExpanded(node, state)) {
                    return expand(node, state);
                }
                node = bestChild(node);
                state.updateMove(node.col, Piece.GREEN);
            }
        }

        private boolean fullyExpanded(Node node, BoardImpl state) {
            if (node.children.isEmpty()) return false;
            for (Node child : node.children) {
                if (state.isLegalMove(child.col)) return false;
            }
            return true;
        }

        private Node expand(Node node, BoardImpl state) {
            List<Integer> legalMoves = new ArrayList<>();
            for (int c = 0; c < Board.NUM_OF_COLS; c++) {
                if (state.isLegalMove(c)) {
                    boolean exists = false;
                    for (Node child : node.children) {
                        if (child.col == c) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) legalMoves.add(c);
                }
            }
            if (legalMoves.isEmpty()) return node;

            int col = legalMoves.get((int) (Math.random() * legalMoves.size()));
            Node newNode = new Node(col, node);
            node.children.add(newNode);
            state.updateMove(col, Piece.GREEN);
            return newNode;
        }

        private Node bestChild(Node node) {
            Node best = null;
            double bestScore = -1;
            for (Node child : node.children) {
                double score = child.getUcb();
                if (score > bestScore) {
                    bestScore = score;
                    best = child;
                }
            }
            return best != null ? best : node;
        }

        private int simulate(BoardImpl state) {
            Piece current = Piece.BLUE;
            while (true) {
                Winner winner = state.findWinner();
                if (winner.getWinningPiece() != Piece.EMPTY) {
                    return winner.getWinningPiece() == Piece.GREEN ? 1 : 0;
                }
                if (!state.existLegalMoves()) return 0;

                List<Integer> moves = new ArrayList<>();
                for (int c = 0; c < Board.NUM_OF_COLS; c++) {
                    if (state.isLegalMove(c)) moves.add(c);
                }
                if (moves.isEmpty()) return 0;

                int move = moves.get((int) (Math.random() * moves.size()));
                state.updateMove(move, current);
                current = current == Piece.BLUE ? Piece.GREEN : Piece.BLUE;
            }
        }

        private void backpropagate(Node node, int result) {
            while (node != null) {
                node.visits++;
                node.wins += result;
                node = node.parent;
            }
        }

        private int getRandomLegalMove(BoardImpl state) {
            List<Integer> moves = new ArrayList<>();
            for (int c = 0; c < Board.NUM_OF_COLS; c++) {
                if (state.isLegalMove(c)) moves.add(c);
            }
            return moves.isEmpty() ? 0 : moves.get((int) (Math.random() * moves.size()));
        }
    }

    public Piece[][] getPieces() {
        return ((BoardImpl) board).getPieces();
    }
}