// EduSphere — небольшие улучшения интерфейса (вся логика приложения — на сервере, в Java).
document.addEventListener('DOMContentLoaded', function () {
    // Подтверждение опасных действий: <form data-confirm="Текст вопроса">
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // Автоматически скрывать уведомления об успехе через 6 секунд
    document.querySelectorAll('.alert-success.auto-dismiss').forEach(function (alert) {
        setTimeout(function () {
            alert.classList.remove('show');
            setTimeout(function () { alert.remove(); }, 300);
        }, 6000);
    });

    // Подсветка активного пункта верхнего меню
    var path = window.location.pathname;
    document.querySelectorAll('.site-nav .nav-link[data-match]').forEach(function (link) {
        var match = link.getAttribute('data-match');
        if (match === '/' ? path === '/' : path.indexOf(match) === 0) {
            link.classList.add('active');
        }
    });

    // Счётчик символов в textarea с data-counter
    document.querySelectorAll('textarea[data-counter]').forEach(function (area) {
        var target = document.getElementById(area.getAttribute('data-counter'));
        if (!target) return;
        var max = area.getAttribute('maxlength') || '';
        var update = function () { target.textContent = area.value.length + (max ? ' / ' + max : ''); };
        area.addEventListener('input', update);
        update();
    });
});
