const hamburger = document.querySelector(".toggle-btn");
const toggler = document.querySelector("#icon");
const overlay = document.querySelector("#overlay");
const sidebar = document.querySelector("#sidebar");

// Função para expandir/recolher o sidebar
hamburger.addEventListener("click", () => {
  const sidebar = document.querySelector("#sidebar");

  // alterna largura expandida/recolhida
  sidebar.classList.toggle("max-w-[260px]");
  sidebar.classList.toggle("max-w-[96px]");

  // alterna ícone principal
  toggler.classList.toggle("fa-angle-double-right"); // fa fa-chevron-right; toggler.classList.toggle("bxs-chevrons-right");
  toggler.classList.toggle("fa-angle-double-left"); // fa fa-chevron-left; toggler.classList.toggle("bxs-chevrons-left");

  // fade apenas em logo e textos (ícones dos links permanecem!)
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
    document.querySelectorAll(".dropdown-menu").forEach(el => {
      // el.classList.add("hidden");
      el.style.maxHeight = "0px"; // animação suave
      const icon = el.previousElementSibling.querySelector(".dropdown-icon");
      if (icon) {
        icon.classList.remove("fa-chevron-up"); // fa-chevron-up ;icon.classList.remove("bx-chevron-up");
        icon.classList.add("fa-chevron-down"); // fa-chevron-down ;icon.classList.add("bx-chevron-down");
      }
    });
    localStorage.setItem("sidebarState", "collapsed");
  } else {
    localStorage.setItem("sidebarState", "expanded");
  }

  // overlay no mobile
  if (window.innerWidth < 768) {
    if (sidebar.classList.contains("max-w-[260px]")) {
      overlay.classList.remove("hidden");
      setTimeout(() => overlay.classList.add("opacity-100"), 50);
    } else {
      overlay.classList.remove("opacity-100");
      setTimeout(() => overlay.classList.add("hidden"), 500);
    }
  }
});

// Função para fechar menu ao clicar no overlay
overlay.addEventListener("click", () => {
  const sidebar = document.querySelector("#sidebar");
  sidebar.classList.remove("max-w-[260px]");
  sidebar.classList.add("max-w-[96px]");

  overlay.classList.remove("opacity-100");
  setTimeout(() => overlay.classList.add("hidden"), 500);

  // reset ícone principal
  toggler.classList.add("fa-angle-double-right");
  toggler.classList.remove("fa-angle-double-left");

  // esconder textos
  document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
    el.classList.add("opacity-0");
    setTimeout(() => el.classList.add("hidden"), 500);
  });

  // fechar dropdowns
  document.querySelectorAll(".sidebar-dropdown").forEach(el => {
    el.classList.add("hidden");
    const icon = el.previousElementSibling.querySelector(".dropdown-icon");
    if (icon) {
      icon.classList.remove("fa-chevron-up");
      icon.classList.add("fa-chevron-down");
    }
  });
});

// Função para abrir/fechar submenus (apenas um aberto por vez)
document.querySelectorAll(".dropdown-toggle").forEach(btn => {
  btn.addEventListener("click", () => {
    // const dropdown = btn.nextElementSibling;
    const dropdown = btn.parentElement.querySelector(".dropdown-menu");
    const icon = btn.querySelector(".dropdown-icon");

    // Fecha todos os outros dropdowns
    document.querySelectorAll(".dropdown-menu").forEach(el => {
      if (el !== dropdown) {
        el.style.maxHeight = "0px";
        const otherIcon = el.previousElementSibling.querySelector(".dropdown-icon");
        if (otherIcon) {
          otherIcon.classList.remove("fa-chevron-up");
          otherIcon.classList.add("fa-chevron-down");
        }
      }
    });

    // Verifica se sidebar está recolhido
    const isCollapsed = sidebar.classList.contains("max-w-[96px]");

    if (isCollapsed) {
      // submenu vira overlay flutuante
      dropdown.classList.add("absolute", "left-full", "top-0", "ml-2", "w-40", "z-50");
    } else {
      // submenu interno
      dropdown.classList.remove("absolute", "left-full", "top-0", "ml-2", "w-40", "z-50");
    }

    // Alterna dropdown clicado
    // dropdown.classList.toggle("hidden");
    if (dropdown.style.maxHeight !== "0px" && dropdown.style.maxHeight !== "") {
      dropdown.style.maxHeight = "0px";
      icon.classList.remove("fa-chevron-up"); // fa fa-chevron-up; icon.classList.add("bx-chevron-down")
      icon.classList.add("fa-chevron-down"); // fa fa-chevron-down; icon.classList.remove("bx-chevron-up");
    } else {
      dropdown.style.maxHeight = dropdown.scrollHeight + "px";
      icon.classList.remove("fa-chevron-up");
      icon.classList.add("fa-chevron-up");
    }
  });
});

// Função para aplicar estado salvo
function applySidebarState() {
  const savedState = localStorage.getItem("sidebarState");
  if (savedState === "collapsed") {
    sidebar.classList.remove("max-w-[260px]");
    sidebar.classList.add("max-w-[96px]");
    toggler.classList.add("fa-angle-double-right");
    toggler.classList.remove("fa-angle-double-left");

    // esconder textos
    document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
      el.classList.add("hidden");
      el.classList.add("opacity-0");
    });

    // fechar dropdowns
    document.querySelectorAll(".sidebar-dropdown").forEach(el => {
      // el.classList.add("hidden");
      el.style.maxHeight = "0px";
      const icon = el.previousElementSibling.querySelector(".dropdown-icon");
      if (icon) {
        icon.classList.remove("fa-chevron-up");
        icon.classList.add("fa-chevron-down");
      }
    });

  } else {
    sidebar.classList.add("max-w-[260px]");
    sidebar.classList.remove("max-w-[96px]");
    toggler.classList.add("fa-angle-double-left");
    toggler.classList.remove("fa-angle-double-right");

    document.querySelectorAll(".sidebar-logo, .sidebar-text, .dropdown-icon").forEach(el => {
      el.classList.remove("hidden");
      el.classList.remove("opacity-0");
    });
  }
}

// Aplica estado salvo ao carregar a página
applySidebarState();

function updateTooltips() {
  const collapsed = sidebar.classList.contains("max-w-[96px]");
  document.querySelectorAll(".sidebar-link i, .dropdown-toggle i").forEach(icon => {
    if (collapsed) {
      // ativa tooltip
      if (icon.classList.contains("bxs-user-account")) {
        icon.setAttribute("title", "Profile");
      }
      if (icon.classList.contains("bxs-bar-chart-alt-2")) {
        icon.setAttribute("title", "Reports");
      }
    } else {
      // remove tooltip quando expandido
      icon.removeAttribute("title");
    }
  });
}

overlay.addEventListener("click", updateTooltips);
