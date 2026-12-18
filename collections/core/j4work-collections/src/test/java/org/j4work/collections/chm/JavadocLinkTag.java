package org.j4work.collections.chm;

/**
 * One tag of a source file that names a type: where it stands, how it is written, and the type it names.
 *
 * @param line the line of the tag in its file, from 1
 * @param text the tag as written, up to and including the name it refers to, with line breaks collapsed
 * @param typeName the type part of the name: empty for the class itself, without member, generic or array part
 */
record JavadocLinkTag(int line, String text, String typeName) {
}
