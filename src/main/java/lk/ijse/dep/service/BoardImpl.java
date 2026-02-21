package lk.ijse.dep.service;

public class BoardImpl implements Board {
    private final Piece[][] pieces;
    private final BoardUI boardUI;

    public BoardImpl(BoardUI boardUI) {
        this.boardUI = boardUI;
        this.pieces = new Piece[NUM_OF_COLS][NUM_OF_ROWS];

        for (int c = 0; c < NUM_OF_COLS; c++) {
            for (int r = 0; r < NUM_OF_ROWS; r++) {
                pieces[c][r] = Piece.EMPTY;
            }
        }
    }

    @Override
    public BoardUI getBoardUI() {
        return boardUI;
    }

    @Override
    public int findNextAvailableSpot(int col) {
        for (int r = 0; r < NUM_OF_ROWS ; r++) {
            if (pieces[col][r] == Piece.EMPTY) return r;
        }
        return -1;
    }

    @Override
    public boolean isLegalMove(int col) {
        return findNextAvailableSpot(col) != -1;
    }

    @Override
    public boolean existLegalMoves() {
        for (int c = 0; c < NUM_OF_COLS; c++) {
            if (isLegalMove(c)) return true;
        }
        return false;
    }

    @Override
    public void updateMove(int col,Piece move) {
        int row = findNextAvailableSpot(col);
        if (row != -1) {
            pieces[col][row] = move;
        }
    }

    @Override
    public Winner findWinner() {
        for (int r = 0; r < NUM_OF_ROWS; r++) {
            for (int c = 0; c <= NUM_OF_COLS - 4; c++) {
                Piece p = pieces[c][r];
                if (p != Piece.EMPTY &&
                    p == pieces[c + 1][r] &&
                    p == pieces[c + 2][r] &&
                    p == pieces[c + 3][r]) {
                    return new Winner(p, c, r, c + 3, r);
                }
            }
        }
        for (int c = 0; c < NUM_OF_COLS; c++) {
            for (int r = 0; r <= NUM_OF_ROWS - 4; r++) {
                Piece p = pieces[c][r];
                if (p != Piece.EMPTY &&
                    p == pieces[c][r + 1] &&
                    p == pieces[c][r + 2] &&
                    p == pieces[c][r + 3]) {
                    return new Winner(p, c, r, c ,r + 3);
                }
            }
        }
        return new Winner(Piece.EMPTY);
    }

    public Piece[][] getPieces() {
        return pieces;
    }

    public void undoMove(int col) {
        for (int r = NUM_OF_ROWS - 1; r >= 0; r--) {
            if (pieces[col][r] != Piece.EMPTY) {
                pieces[col][r] = Piece.EMPTY;
                break;
            }
        }
    }
}

