const DIRECTIVE = /^(eslint|prettier-ignore|istanbul|global|@ts-|#region|#endregion)/;

export default {
  rules: {
    "comment-style": {
      meta: {
        type: "suggestion",
        schema: [],
        messages: {
          noBlock: "Use // comments instead of /* */ (comments in JSX must use {/* ... */}).",
          jsxLine: "Comments in the JSX portion must be written as {/* ... */}.",
          punctuation:
            "Comments must end with punctuation (. ! ?) unless they are ALL CAPS section dividers.",
        },
      },
      create(context) {
        const { sourceCode } = context;

        return {
          "Program:exit"() {
            const comments = sourceCode.getAllComments();

            comments.forEach((comment, index) => {
              const text = comment.value.trim();

              // Skip tooling directives and triple-slash references.
              if (comment.value.startsWith("/") || DIRECTIVE.test(text)) {
                return;
              }

              // JSX comments live inside an empty expression container: {/* ... */}.
              const node = sourceCode.getNodeByRangeIndex(comment.range[0]);
              const inJsx = node?.type === "JSXEmptyExpression";

              if (comment.type === "Block" && !inJsx) {
                context.report({ loc: comment.loc, messageId: "noBlock" });
                return;
              }
              if (comment.type === "Line" && inJsx) {
                context.report({ loc: comment.loc, messageId: "jsxLine" });
                return;
              }

              // For multi-line // comments, only the last line needs punctuation.
              const next = comments[index + 1];
              if (
                comment.type === "Line" &&
                next?.type === "Line" &&
                next.loc.start.line === comment.loc.end.line + 1
              ) {
                return;
              }

              if (!/[A-Za-z]/.test(text)) {
                return;
              }

              // ALL CAPS comments are section dividers and need no punctuation.
              if (text === text.toUpperCase()) {
                return;
              }

              if (!/[.!?]$/.test(text)) {
                context.report({ loc: comment.loc, messageId: "punctuation" });
              }
            });
          },
        };
      },
    },
  },
};