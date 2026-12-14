'use strict';

// Turns a title into a web-friendly name: "Hello World" becomes "hello-world".
function slugify(text) {
  return text.toLowerCase().replace(/[^a-z0-9]+/g, '-');
}

module.exports = { slugify };
