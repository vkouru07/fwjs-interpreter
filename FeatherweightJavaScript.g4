grammar FeatherweightJavaScript;


@header { package edu.sjsu.fwjs.parser; }

// Reserved words
IF        : 'if' ;
ELSE      : 'else' ;
WHILE	  : 'while';
FUNCTION  : 'function';
VAR		  : 'var';
PRINT	  : 'print';

// Literals
INT       : [1-9][0-9]* | '0' ;
BOOL	  : 'true' | 'false';
NULL	  : 'null';



// Symbols
MUL       : '*' ;
DIV       : '/' ;
SEPARATOR : ';' ;

// added more symbols
ADD       : '+' ;
SUB       : '-' ;
MOD       : '%' ;
GT        : '>' ;
LT        : '<' ;
ASSIGN    : '=' ;
GE        : '>=' ;
LE        : '<=' ;
EQ        : '==' ;

// rules for variable names
ID        : [a-zA-Z_][a-zA-Z0-9_]* ; 


// Whitespace and comments
NEWLINE   : '\r'? '\n' -> skip ;
LINE_COMMENT  : '//' ~[\n\r]* -> skip ;
WS            : [ \t]+ -> skip ; // ignore whitespace
BLOCK_COMMENT : '/*' .*? '*/' -> skip ;


// ***Paring rules ***

/** The start rule */
prog: stat+ ;

stat: expr SEPARATOR                                    # bareExpr
    | IF '(' expr ')' block ELSE block                  # ifThenElse
    | IF '(' expr ')' block                             # ifThen
    | WHILE '(' expr ')' block 							# while
    | PRINT '(' expr ')' SEPARATOR? 					# print
    | SEPARATOR											# empty
    ;

expr: expr args 										# FuncApp
    | expr op=( MUL | DIV | MOD ) expr                  # MulDivMod
	| expr op=( ADD | SUB ) expr 						# AddSub
	| expr op=( LT | LE | GT | GE | EQ ) expr 	        # Compare
	| FUNCTION params block 							# FuncDec
	| VAR ID ASSIGN expr 								# VarDec
	| ID 												# VarRef
	| ID ASSIGN expr 									# Assign
    | INT                                               # int
    | BOOL 												# bool
    | NULL 												# null
    | '(' expr ')'                                      # parens
    ;

block: '{' stat* '}'                                    # fullBlock
     | stat                                             # simpBlock
     ;

params: '(' (ID (',' ID)* )? ')' ;

args: '(' (expr (',' expr)* )? ')' ;

