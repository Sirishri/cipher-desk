(function () {
  var card = document.querySelector(".card");
  if (!card) return;
  var hdr = card.querySelector("header");
  var nav = card.querySelector("nav");
  var bar = document.createElement("div");
  bar.className = "topbar";
  var inner = document.createElement("div");
  inner.className = "topbar-inner";
  if (hdr) inner.appendChild(hdr);
  if (nav) inner.appendChild(nav);
  bar.appendChild(inner);
  document.body.insertBefore(bar, document.body.firstChild);
})();function setTheme(name) {
  document.documentElement.setAttribute("data-theme", name);
  try { localStorage.setItem("theme", name); } catch (e) {}
  document.querySelectorAll(".themes button").forEach(function (b) {
    b.classList.toggle("on", b.dataset.t === name);
  });
}

document.querySelectorAll(".themes button").forEach(function (b) {
  b.addEventListener("click", function () { setTheme(b.dataset.t); });
});

var savedTheme = "sandstone";
try { savedTheme = localStorage.getItem("theme") || "sandstone"; } catch (e) {}
setTheme(savedTheme);