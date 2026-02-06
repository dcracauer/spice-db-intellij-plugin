package com.github.dcracauer.spicedbplugin.lexer;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;

import static com.github.dcracauer.spicedbplugin.psi.SpiceDbTypes.*;
import static com.intellij.psi.TokenType.BAD_CHARACTER;
import static com.intellij.psi.TokenType.WHITE_SPACE;

%%

%class _SpiceDbLexer
%implements FlexLexer
%unicode
%function advance
%type IElementType
%eof{  return;
%eof}

ALPHA_LOWER = [a-z]
DIGIT = [0-9]
IDENTIFIER = ({ALPHA_LOWER} | "_") ({ALPHA_LOWER} | {DIGIT} | "_")*
WHITE_SPACE = [ \t\f\r\n]+
LINE_COMMENT = "//" [^\r\n]*
BLOCK_COMMENT = "/*" [^*] ~"*/" | "/*" "*"+ "/"
DOC_COMMENT = "/**" ([^*] | \*+ [^*/])* "*"+ "/"
STRING_LITERAL = \" ([^\"\\] | \\.)* \"
NUMBER = {DIGIT}+

%%

<YYINITIAL> {
    {WHITE_SPACE}        { return WHITE_SPACE; }

    {DOC_COMMENT}        { return DOC_COMMENT; }
    {BLOCK_COMMENT}      { return BLOCK_COMMENT; }
    {LINE_COMMENT}       { return LINE_COMMENT; }

    "definition"         { return DEFINITION_KEYWORD; }
    "caveat"             { return CAVEAT_KEYWORD; }
    "relation"           { return RELATION_KEYWORD; }
    "permission"         { return PERMISSION_KEYWORD; }
    "nil"                { return NIL_KEYWORD; }
    "with"               { return WITH_KEYWORD; }
    "import"             { return IMPORT_KEYWORD; }
    "partial"            { return PARTIAL_KEYWORD; }

    "{"                  { return LBRACE; }
    "}"                  { return RBRACE; }
    "("                  { return LPAREN; }
    ")"                  { return RPAREN; }
    "->"                 { return ARROW; }
    "..."                { return ELLIPSIS; }
    "|"                  { return PIPE; }
    "+"                  { return PLUS; }
    "-"                  { return MINUS; }
    "&"                  { return AMPERSAND; }
    "#"                  { return HASH; }
    "="                  { return EQUALS; }
    ":"                  { return COLON; }
    "*"                  { return STAR; }
    ","                  { return COMMA; }
    "/"                  { return SLASH; }
    "."                  { return DOT; }

    {STRING_LITERAL}     { return STRING_LITERAL; }
    {IDENTIFIER}         { return IDENTIFIER; }
    {NUMBER}             { return NUMBER; }
}

[^]                      { return BAD_CHARACTER; }
