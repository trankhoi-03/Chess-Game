package piece;

import java.util.ArrayList;
import java.util.List;

import main.Board;
import main.GamePanel;


public class Move {
    public int startRow, startColumn;
    public int endRow, endColumn;

    public Piece movingPiece;
    public Piece capturedPiece;

    public boolean isPromotion;
    public boolean isCastling;
    public boolean isEnpassant;
    public GamePanel gamePanel;

    public Move(Piece movingPiece, int startRow, int startColumn, int endRow, int endColumn) {
        this.movingPiece = movingPiece;
        this.startRow = startRow;   
        this.startColumn = startColumn;
        this.endRow = endRow;
        this.endColumn = endColumn;
        this.capturedPiece = null;
        this.isPromotion = false;
        this.isCastling = false;
        this.isEnpassant = false;
    }

    public Move(Piece movingPiece, int startRow, int startColumn, int endRow, int endColumn, Piece capturedPiece) {
        this(movingPiece, startRow, startColumn, endRow, endColumn);
        this.capturedPiece = capturedPiece;
    }

    public void setPromotion(boolean isPromotion) {
        this.isPromotion = isPromotion;
    }
    
    public void setCastling(boolean isCastling) {
        this.isCastling = isCastling;
    }

    public void setEnpassant(boolean isEnpassant) {
        this.isEnpassant = isEnpassant;
    }

    public void applyMove() {
        movingPiece.row = endRow;
        movingPiece.column = endColumn;
        movingPiece.updatePosition();

        if (capturedPiece != null) {
            GamePanel.simPieces.remove(capturedPiece);
        }

        if (isCastling) {
            handleCastling();
        }

        if (isPromotion) {
            gamePanel.promoting();
        }
    }


    private void handleCastling() {
        if (endColumn > startColumn) {
            Piece rook = GamePanel.getPieceAt(startRow, 7);
            if (rook != null) {
                rook.column = 5;
                rook.updatePosition();
            }
        }
        else {
            Piece rook = GamePanel.getPieceAt(startRow, 0);
            if (rook != null) {
                rook.column = 3;
                rook.updatePosition();
            }
        }
    }    

    public Move calcualateBestMove(Board board, boolean isWhite, int depth) {
        Move bestMove = null;
        int bestScore = isWhite ? Integer.MIN_VALUE : Integer.MAX_VALUE;

        List<Move> validMoves = getAllValidMoves(board, isWhite);

        for (Move move : validMoves) {
            board.makeMove(move); 

            int score = minimax(board, depth - 1, Integer.MIN_VALUE, Integer.MAX_VALUE, isWhite == false);

            board.undoMove(move);

            if (isWhite) {
                if (score > bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
            }
            else {
                if (score < bestScore) {
                    bestScore = score;
                    bestMove = move;
                }
            }
        }
        return bestMove;
    }

    private List<Move> getAllValidMoves(Board board, boolean isWhite) {
        List<Move> validMoves = new ArrayList<>();
        for (Piece piece : board.getPieces(isWhite)) {
            validMoves.addAll(piece.getValidMoves(board, isWhite));

        }
        return validMoves;
    }
}
