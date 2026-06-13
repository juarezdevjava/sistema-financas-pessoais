const hamburger = document.querySelector(".toggle-btn");
const toggler = document.querySelector("#icon");
const sidebar = document.querySelector("#sidebar");

// Função para aplicar estado salvo
function applySidebarState() {
  const savedState = localStorage.getItem("sidebarState");
  if (savedState === "collapsed") {
    sidebar.classList.remove("max-w-[260px]");
    sidebar.classList.add("max-w-[96px]");
    toggler.classList.add("bxs-chevrons-right");
    toggler.classList.remove("bxs-chevrons-left");

    // esconder textos
    document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
      el.classList.add("hidden");
      el.classList.add("opacity-0");
    });

    // fechar dropdowns
    document.querySelectorAll(".sidebar-dropdown").forEach(el => {
      el.classList.add("hidden");
      const icon = el.previousElementSibling.querySelector(".dropdown-icon");
      if (icon) {
        icon.classList.remove("bx-chevron-up");
        icon.classList.add("bx-chevron-down");
      }
    });
  } else {
    sidebar.classList.add("max-w-[260px]");
    sidebar.classList.remove("max-w-[96px]");
    toggler.classList.add("bxs-chevrons-left");
    toggler.classList.remove("bxs-chevrons-right");

    document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
      el.classList.remove("hidden");
      el.classList.remove("opacity-0");
    });
  }
}

// Aplica estado salvo ao carregar a página
applySidebarState();

// Toggle do menu
hamburger.addEventListener("click", () => {
  sidebar.classList.toggle("max-w-[260px]");
  sidebar.classList.toggle("max-w-[96px]");
  toggler.classList.toggle("bxs-chevrons-right");
  toggler.classList.toggle("bxs-chevrons-left");

  // fade apenas em logo e textos
  document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
    if (sidebar.classList.contains("max-w-[96px]")) {
      el.classList.add("opacity-0");
      setTimeout(() => el.classList.add("hidden"), 500);
    } else {
      el.classList.remove("hidden");
      setTimeout(() => el.classList.remove("opacity-0"), 50);
    }
  });

  // fecha dropdowns ao recolher
  if (sidebar.classList.contains("max-w-[96px]")) {
    document.querySelectorAll(".sidebar-dropdown").forEach(el => {
      el.classList.add("hidden");
      const icon = el.previousElementSibling.querySelector(".dropdown-icon");
      if (icon) {
        icon.classList.remove("bx-chevron-up");
        icon.classList.add("bx-chevron-down");
      }
    });
    localStorage.setItem("sidebarState", "collapsed");
  } else {
    localStorage.setItem("sidebarState", "expanded");
  }
});

// Submenus: apenas um aberto por vez
document.querySelectorAll(".dropdown-toggle").forEach(btn => {
  btn.addEventListener("click", () => {
    const dropdown = btn.nextElementSibling;
    const icon = btn.querySelector(".dropdown-icon");

    // fecha outros dropdowns
    document.querySelectorAll(".sidebar-dropdown").forEach(el => {
      if (el !== dropdown) {
        el.classList.add("hidden");
        const otherIcon = el.previousElementSibling.querySelector(".dropdown-icon");
        if (otherIcon) {
          otherIcon.classList.remove("bx-chevron-up");
          otherIcon.classList.add("bx-chevron-down");
        }
      }
    });

    // alterna dropdown clicado
    dropdown.classList.toggle("hidden");

    // alterna ícone chevron
    if (dropdown.classList.contains("hidden")) {
      icon.classList.remove("bx-chevron-up");
      icon.classList.add("bx-chevron-down");
    } else {
      icon.classList.remove("bx-chevron-down");
      icon.classList.add("bx-chevron-up");
    }
  });
});
