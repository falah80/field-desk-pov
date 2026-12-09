(function () {
  var button = document.querySelector(".menu-btn");
  var sidebar = document.querySelector(".sidebar");
  if (button && sidebar) {
    button.addEventListener("click", function () {
      var open = sidebar.classList.toggle("open");
      button.setAttribute("aria-expanded", open ? "true" : "false");
    });
  }

  var boxes = document.querySelectorAll(".check input[type=checkbox][id]");
  boxes.forEach(function (box) {
    var key = "fielddesk-pov:" + box.id;
    if (window.localStorage.getItem(key) === "1") box.checked = true;
    box.addEventListener("change", function () {
      window.localStorage.setItem(key, box.checked ? "1" : "0");
    });
  });
})();
