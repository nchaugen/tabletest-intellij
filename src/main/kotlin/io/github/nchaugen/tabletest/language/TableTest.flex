package io.github.nchaugen.tabletest.language;

import com.intellij.lexer.FlexLexer;
import com.intellij.psi.tree.IElementType;
import io.github.nchaugen.tabletest.language.psi.TableTestTypes;
import com.intellij.psi.TokenType;
import java.util.Stack;

%%

%class TableTestLexer
%implements FlexLexer
%unicode
%function advance
%type IElementType
%eof{  return;
%eof}

%{
    Stack<Integer> stateStack = new Stack<>();
%}

CRLF=\r?\n
// Whitespace is every character up to the space, as in the format; a line feed ends the line.
WHITESPACE=[\x00-\x09\x0B-\x20]

COMMENT=[^\r\n]+
DATA_CHAR=[^\x00-\x20]
UNQUOTED_STRING=[^|\[\{\"\'\x00-\x20]([^|\r\n]*[^|\x00-\x20])?

DQ_CONTENT=[^\"\r\n]*
SQ_CONTENT=[^\'\r\n]*

// An opening quote with no closing quote on the line is text, up to the next pipe
UNMATCHED_DQ_STRING=\"([^\"|\r\n]*[^\"|\x00-\x20])?
UNMATCHED_SQ_STRING=\'([^\'|\r\n]*[^\'|\x00-\x20])?

MAP_KEY_STRING=[^|,:\[\]\{\}\"\'\x00-\x20]([^|,:\[\]\r\n]*[^|,:\[\]\x00-\x20])?
UNQUOTED_ELEMENT_STRING=[^|,:\[\]\{\}\"\'\x00-\x20]([^,|:\]\}\r\n]*[^,|:\]\}\x00-\x20])?

%state HEADER_ROW, DATA, DATA_ROW, COMMENT_LINE, INITIAL_COMMENT_LINE, DOUBLE_QUOTED, SINGLE_QUOTED, COMPOUND

%%

<YYINITIAL> {
    "//"            { yybegin(INITIAL_COMMENT_LINE); return TableTestTypes.LINE_COMMENT; }
    {DATA_CHAR}     { yypushback(1); yybegin(HEADER_ROW); }
    {CRLF}          { return TableTestTypes.INITIAL_NEWLINE; }
 }

<INITIAL_COMMENT_LINE> {
    {COMMENT} { return TableTestTypes.COMMENT; }
    {CRLF}    { yybegin(YYINITIAL); return TableTestTypes.NEWLINE; }
}

<HEADER_ROW> {
    \[\:\]              { return TableTestTypes.EMPTY_MAP; }
    \[                  { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACKET; }
    \{                  { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACE; }

    \" [^\"\r\n]* \? \" { return TableTestTypes.OUTPUT_HEADER; }
    \' [^\'\r\n]* \? \' { return TableTestTypes.OUTPUT_HEADER; }
    \" {DQ_CONTENT} \"  { return TableTestTypes.INPUT_HEADER; }
    \' {SQ_CONTENT} \'  { return TableTestTypes.INPUT_HEADER; }
    {UNMATCHED_DQ_STRING} { return TableTestTypes.INPUT_HEADER; }
    {UNMATCHED_SQ_STRING} { return TableTestTypes.INPUT_HEADER; }

    {UNQUOTED_STRING}\? { return TableTestTypes.OUTPUT_HEADER; }
    {UNQUOTED_STRING}   { return TableTestTypes.INPUT_HEADER; }
    \|                  { return TableTestTypes.PIPE; }
    {CRLF}              { yybegin(DATA); return TableTestTypes.NEWLINE; }
}

<DATA> {
    "//"        { yybegin(COMMENT_LINE); return TableTestTypes.LINE_COMMENT; }
    {DATA_CHAR} { yypushback(1); yybegin(DATA_ROW); }
    {CRLF}      { return TableTestTypes.BLANK_LINE; }
}

<DATA_ROW> {
    \[\:\]             { return TableTestTypes.EMPTY_MAP; }
    \[                 { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACKET; }
    \{                 { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACE; }
    
    // Matched quotes - enter quoted state only if closing quote exists on same line
    \" / {DQ_CONTENT} \"  { stateStack.push(yystate()); yybegin(DOUBLE_QUOTED); return TableTestTypes.DOUBLE_QUOTE; }
    \' / {SQ_CONTENT} \'  { stateStack.push(yystate()); yybegin(SINGLE_QUOTED); return TableTestTypes.SINGLE_QUOTE; }
    
    {UNMATCHED_DQ_STRING} { return TableTestTypes.STRING_VALUE; }
    {UNMATCHED_SQ_STRING} { return TableTestTypes.STRING_VALUE; }

    {UNQUOTED_STRING}  { return TableTestTypes.STRING_VALUE; }
    \|                 { return TableTestTypes.PIPE; }
    {CRLF}             { yybegin(DATA); return TableTestTypes.NEWLINE; }
}

<COMMENT_LINE> {
    {COMMENT} { return TableTestTypes.COMMENT; }
    {CRLF}    { yybegin(DATA); return TableTestTypes.NEWLINE; }
}

<DOUBLE_QUOTED> {
    \"             { yybegin(stateStack.pop()); return TableTestTypes.DOUBLE_QUOTE; }
    [^\"\r\n]+     { return TableTestTypes.STRING_VALUE; }
}

<SINGLE_QUOTED> {
    \'             { yybegin(stateStack.pop()); return TableTestTypes.SINGLE_QUOTE; }
    [^\'\r\n]+     { return TableTestTypes.STRING_VALUE; }
}

<COMPOUND> {
    \]                  { yybegin(stateStack.pop()); return TableTestTypes.RIGHT_BRACKET; }
    \}                  { yybegin(stateStack.pop()); return TableTestTypes.RIGHT_BRACE; }
    
    // Quoted map keys
    \" {DQ_CONTENT} \" / {WHITESPACE}* \: { return TableTestTypes.MAP_KEY; }
    \' {SQ_CONTENT} \' / {WHITESPACE}* \: { return TableTestTypes.MAP_KEY; }
    
    // Matched quotes - enter quoted state only if closing quote exists on same line
    \" / {DQ_CONTENT} \"  { stateStack.push(yystate()); yybegin(DOUBLE_QUOTED); return TableTestTypes.DOUBLE_QUOTE; }
    \' / {SQ_CONTENT} \'  { stateStack.push(yystate()); yybegin(SINGLE_QUOTED); return TableTestTypes.SINGLE_QUOTE; }
    
    \[\:\]              { return TableTestTypes.EMPTY_MAP; }
    \[                  { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACKET; }
    \{                  { stateStack.push(yystate()); yybegin(COMPOUND); return TableTestTypes.LEFT_BRACE; }
    \,                  { return TableTestTypes.COMMA; }
    \:                  { return TableTestTypes.COLON; }
    {MAP_KEY_STRING} / {WHITESPACE}* \: { return TableTestTypes.MAP_KEY; }
    {UNQUOTED_ELEMENT_STRING} { return TableTestTypes.STRING_VALUE; }
}

{WHITESPACE}+           { return TokenType.WHITE_SPACE; }
[^]                     { return TokenType.BAD_CHARACTER; }
