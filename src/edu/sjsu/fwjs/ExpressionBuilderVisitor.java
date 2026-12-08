package edu.sjsu.fwjs;

import java.util.ArrayList;
import java.util.List;

import edu.sjsu.fwjs.parser.FeatherweightJavaScriptBaseVisitor;
import edu.sjsu.fwjs.parser.FeatherweightJavaScriptParser;

public class ExpressionBuilderVisitor extends FeatherweightJavaScriptBaseVisitor<Expression>{
    @Override
    public Expression visitProg(FeatherweightJavaScriptParser.ProgContext ctx) {
        List<Expression> stmts = new ArrayList<Expression>();
        for (int i=0; i<ctx.stat().size(); i++) {
            Expression exp = visit(ctx.stat(i));
            if (exp != null) stmts.add(exp);
        }
        return listToSeqExp(stmts);
    }

    @Override
    public Expression visitBareExpr(FeatherweightJavaScriptParser.BareExprContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Expression visitIfThenElse(FeatherweightJavaScriptParser.IfThenElseContext ctx) {
        Expression cond = visit(ctx.expr());
        Expression thn = visit(ctx.block(0));
        Expression els = visit(ctx.block(1));
        return new IfExpr(cond, thn, els);
    }

    @Override
    public Expression visitIfThen(FeatherweightJavaScriptParser.IfThenContext ctx) {
        Expression cond = visit(ctx.expr());
        Expression thn = visit(ctx.block());
        return new IfExpr(cond, thn, null);
    }

    @Override
    public Expression visitInt(FeatherweightJavaScriptParser.IntContext ctx) {
        int val = Integer.valueOf(ctx.INT().getText());
        return new ValueExpr(new IntVal(val));
    }

    @Override
    public Expression visitParens(FeatherweightJavaScriptParser.ParensContext ctx) {
        return visit(ctx.expr());
    }

    @Override
    public Expression visitFullBlock(FeatherweightJavaScriptParser.FullBlockContext ctx) {
        List<Expression> stmts = new ArrayList<Expression>();
        for (int i=1; i<ctx.getChildCount()-1; i++) {
            Expression exp = visit(ctx.getChild(i));
            stmts.add(exp);
        }
        return listToSeqExp(stmts);
    }

    /**
     * Converts a list of expressions to one sequence expression,
     * if the list contained more than one expression.
     */
    private Expression listToSeqExp(List<Expression> stmts) {
        if (stmts.isEmpty()) return null;
        Expression exp = stmts.get(0);
        for (int i=1; i<stmts.size(); i++) {
            exp = new SeqExpr(exp, stmts.get(i));
        }
        return exp;
    }

    @Override
    public Expression visitSimpBlock(FeatherweightJavaScriptParser.SimpBlockContext ctx) {
        return visit(ctx.stat());
    }

    // added new code below:

    // get operation for binary expressions
    public Op getOp(String op) {
        switch (op) {
            case "+": return Op.ADD;
            case "-": return Op.SUBTRACT;
            case "*": return Op.MULTIPLY;
            case "/": return Op.DIVIDE;
            case "%": return Op.MOD;
            case "==": return Op.EQ;
            case "<": return Op.LT;
            case ">": return Op.GT;
            case "<=": return Op.LE;
            case ">=": return Op.GE;
            default: throw new RuntimeException("Unknown operator: " + op);
        }
    }

    // multiply, divide, and mod from the grammar
    @Override
    public Expression visitMulDivMod(FeatherweightJavaScriptParser.MulDivModContext ctx) {
        Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op = getOp(ctx.op.getText());
        return new BinOpExpr(op, first, second);
    }

    // add and subtract from the grammar
    @Override
    public Expression visitAddSub(FeatherweightJavaScriptParser.AddSubContext ctx) {
        Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op = getOp(ctx.op.getText());
        return new BinOpExpr(op, first, second);
    }
    // compare from the grammar, handles all comparisonn operators
    @Override 
    public Expression visitCompare(FeatherweightJavaScriptParser.CompareContext ctx) {
        Expression first = visit(ctx.expr(0));
        Expression second = visit(ctx.expr(1));
        Op op = getOp(ctx.op.getText());
        return new BinOpExpr(op, first, second);
    }

    @Override
    public Expression visitWhile(FeatherweightJavaScriptParser.WhileContext ctx) {
        Expression condition = visit(ctx.expr());
        Expression body = visit(ctx.block());
        return new WhileExpr(condition, body);
    }

    @Override
    public Expression visitPrint(FeatherweightJavaScriptParser.PrintContext ctx){
        Expression exp = visit(ctx.expr());
        return new PrintExpr(exp);
    }

    @Override
    public Expression visitFuncDec(FeatherweightJavaScriptParser.FuncDecContext ctx){
        //String name = ctx.ID().getText(); <-- anonymus function have no names

        List<String> p = new ArrayList<String>();
        for(int i = 0; i < ctx.params().ID().size(); i++){
            p.add(ctx.params().ID(i).getText());
        }

        Expression body = visit(ctx.block());
        return new FunctionDeclExpr(p, body);
    }

    @Override
    public Expression visitFuncApp(FeatherweightJavaScriptParser.FuncAppContext ctx){
        Expression f = visit(ctx.expr());
        
        List<Expression> args = new ArrayList<Expression>();
        for (var arg : ctx.args().expr()) {
            args.add(visit(arg));
        }

        return new FunctionAppExpr(f, args);
    }

    @Override
    public Expression visitAssign(FeatherweightJavaScriptParser.AssignContext ctx){
        Expression exp = visit(ctx.expr());
        return new AssignExpr(ctx.ID().getText(), exp);
    }

    @Override
    public Expression visitBool(FeatherweightJavaScriptParser.BoolContext ctx){
        boolean val = Boolean.parseBoolean(ctx.BOOL().getText());
        return new ValueExpr(new BoolVal(val));
    }

    @Override
    public Expression visitNull(FeatherweightJavaScriptParser.NullContext ctx){
        return new ValueExpr(new NullVal());
    }
    
    @Override
    public Expression visitVarDec(FeatherweightJavaScriptParser.VarDecContext ctx){
        String varstring = ctx.VAR().getText();
        Expression expr = visit (ctx.expr());
        return new VarDeclExpr (varstring, expr);
    }

    @Override
    public Expression visitVarRef(FeatherweightJavaScriptParser.VarRefContext ctx){
        return new VarExpr (ctx.ID().getText());
    }


}
